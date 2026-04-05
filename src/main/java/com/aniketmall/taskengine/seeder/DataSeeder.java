package com.aniketmall.taskengine.seeder;

import com.aniketmall.taskengine.model.Task;
import com.aniketmall.taskengine.service.TaskService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class DataSeeder {

    @Autowired private TaskService service;

    @PostConstruct
    public void seed() {
        for (int i = 0; i < 50; i++) {
            Task t = new Task();
            t.setType("TYPE_" + (i % 3));
            t.setPriority(new Random().nextInt(5) + 1);
            t.setPayload("{}");

            service.create(t, "client_" + (i % 5));
        }
    }
}