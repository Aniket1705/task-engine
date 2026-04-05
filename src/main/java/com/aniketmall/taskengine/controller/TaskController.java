package com.aniketmall.taskengine.controller;

import com.aniketmall.taskengine.model.Status;
import com.aniketmall.taskengine.model.Task;
import com.aniketmall.taskengine.service.SseService;
import com.aniketmall.taskengine.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/tasks")
@CrossOrigin
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    @Autowired private TaskService service;
    @Autowired private SseService sse;

    @PostMapping
    public Task create(@RequestBody Task task,
                       @RequestHeader("client-id") String clientId) {
        log.info("Received task creation request from client {}", clientId);
        return service.create(task, clientId);
    }

    @GetMapping
    public Page<Task> list(Pageable pageable) {
        return service.get(pageable);
    }

    // FILTER API
    @GetMapping("/filter")
    public Page<Task> filter(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false) LocalDateTime start,
            @RequestParam(required = false) LocalDateTime end,
            Pageable pageable) {
        log.info("Filtering tasks with status={}, type={}, priority={}", status, type, priority);
        return service.filterTasks(status, type, priority, start, end, pageable);
    }

    // CANCEL API
    @DeleteMapping("/{id}")
    public void cancel(@PathVariable Long id) {
        log.info("Received cancel request for task {}", id);
        service.cancel(id);
    }

    @GetMapping("/stream")
    public SseEmitter stream() {
        return sse.add();
    }
}