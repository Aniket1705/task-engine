package com.aniketmall.taskengine.service;

import com.aniketmall.taskengine.filter.TaskSpecification;
import com.aniketmall.taskengine.model.Status;
import com.aniketmall.taskengine.model.Task;
import com.aniketmall.taskengine.queue.TaskQueueManager;
import com.aniketmall.taskengine.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TaskService {

    @Autowired private TaskRepository repo;
    @Autowired private TaskQueueManager queue;
    @Autowired private SseService sse;

    private final Map<String, List<Long>> rateLimit = new ConcurrentHashMap<>();
    private final Set<Long> cancelledTasks = ConcurrentHashMap.newKeySet();
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    // CREATE
    public Task create(Task task, String clientId) {
        log.info("Creating task for client {} with priority {}", clientId, task.getPriority());
        if (!allowed(clientId)) {
            throw new RuntimeException("Rate limit exceeded");
        }

        task.setClientId(clientId);
        task.setStatus(Status.QUEUED);
        task.setCreatedAt(LocalDateTime.now());
        task.setProgress(0);

        repo.save(task);
        log.info("Task {} created and added to queue", task.getId());
        queue.add(task);
        sse.send(task);

        return task;
    }

    // LIST
    public Page<Task> get(Pageable pageable) {
        return repo.findAll(pageable);
    }

    // FILTER
    public Page<Task> filterTasks(Status status, String type, Integer priority,
                                  LocalDateTime start, LocalDateTime end,
                                  Pageable pageable) {

        return repo.findAll(
                TaskSpecification.filter(status, type, priority, start, end),
                pageable
        );
    }

    // CANCEL
    public void cancel(Long taskId) {
        log.warn("Task {} cancelled by client", taskId);
        Task task = repo.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        cancelledTasks.add(taskId);
        task.setStatus(Status.FAILED);
        repo.save(task);
        sse.send(task);
    }

    // EXECUTION
    public void execute(Task task) {
        log.info("Executing task {}", task.getId());
        try {
            task.setStatus(Status.RUNNING);
            repo.save(task);
            sse.send(task);

            for (int i = 0; i <= 100; i += 20) {
                log.info("Task {} progress: {}%", task.getId(), i);
                if (cancelledTasks.contains(task.getId())) {
                    log.warn("Task {} stopped due to cancellation", task.getId());
                    task.setStatus(Status.FAILED);
                    repo.save(task);
                    sse.send(task);
                    return;
                }

                Thread.sleep(2000);

                task.setProgress(i);
                repo.save(task);
                sse.send(task);
            }

            task.setStatus(Status.COMPLETED);

        } catch (Exception e) {

            if (task.getRetries() < 3) {

                task.setRetries(task.getRetries() + 1);
                queue.add(task);
                return;
            }
            log.error("Task {} failed after max retries", task.getId());
            task.setStatus(Status.DEAD);
        }

        repo.save(task);
        sse.send(task);
    }

    // RATE LIMIT
    private boolean allowed(String clientId) {
        long now = System.currentTimeMillis();

        rateLimit.putIfAbsent(clientId, new ArrayList<>());
        List<Long> list = rateLimit.get(clientId);

        list.removeIf(t -> now - t > 60000);

        if (list.size() >= 10) return false;

        list.add(now);
        return true;
    }
}