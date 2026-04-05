package com.aniketmall.taskengine.queue;

import com.aniketmall.taskengine.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class TaskQueueManager {

    private final Map<String, PriorityQueue<Task>> clientQueues = new ConcurrentHashMap<>();
    private final Queue<String> rotation = new ConcurrentLinkedQueue<>();
    private static final Logger log = LoggerFactory.getLogger(TaskQueueManager.class);

    public synchronized void add(Task task) {
        log.info("Task {} added to queue for client {}", task.getId(), task.getClientId());
        clientQueues
            .computeIfAbsent(task.getClientId(),
                k -> new PriorityQueue<>(Comparator.comparing(Task::getPriority).reversed()))
            .add(task);

        rotation.add(task.getClientId());
    }

    public synchronized Task next() {
        log.info("Picking next task for execution");
        int size = rotation.size();

        for (int i = 0; i < size; i++) {
            String client = rotation.poll();
            PriorityQueue<Task> q = clientQueues.get(client);

            if (q != null && !q.isEmpty()) {
                rotation.add(client);
                return q.poll();
            }
            rotation.add(client);
        }
        return null;
    }
}