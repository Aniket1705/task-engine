package com.aniketmall.taskengine.worker;

import com.aniketmall.taskengine.model.Task;
import com.aniketmall.taskengine.queue.TaskQueueManager;
import com.aniketmall.taskengine.service.TaskService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class WorkerPool {

    private final ExecutorService executor = Executors.newFixedThreadPool(5);
    private static final Logger log = LoggerFactory.getLogger(WorkerPool.class);

    @Autowired private TaskQueueManager queue;
    @Autowired private TaskService service;

    @PostConstruct
    public void start() {
        log.info("Starting worker pool with 5 threads");
        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                while (true) {
                    Task task = queue.next();
                    if (task != null) {
                        service.execute(task);
                    }
                }
            });
        }
    }
}