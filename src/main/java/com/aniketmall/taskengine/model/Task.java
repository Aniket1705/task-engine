package com.aniketmall.taskengine.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private int priority;

    @Enumerated(EnumType.STRING)
    private Status status;

    private String clientId;

    @Column(columnDefinition = "TEXT")
    private String payload;

    private int retries;
    private int progress;

    private LocalDateTime createdAt;
}