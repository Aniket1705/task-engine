package com.aniketmall.taskengine.service;

import com.aniketmall.taskengine.model.Task;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SseService {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter add() {
        SseEmitter emitter = new SseEmitter();
        emitters.add(emitter);
        return emitter;
    }

    public void send(Task task) {
        emitters.forEach(e -> {
            try {
                e.send(task);
            } catch (Exception ex) {
                emitters.remove(e);
            }
        });
    }
}