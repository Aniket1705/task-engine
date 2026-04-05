package com.aniketmall.taskengine.filter;

import com.aniketmall.taskengine.model.Status;
import com.aniketmall.taskengine.model.Task;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class TaskSpecification {

    public static Specification<Task> filter(
            Status status,
            String type,
            Integer priority,
            LocalDateTime start,
            LocalDateTime end) {

        return (root, query, cb) -> {

            var predicate = cb.conjunction();

            if (status != null)
                predicate = cb.and(predicate, cb.equal(root.get("status"), status));

            if (type != null)
                predicate = cb.and(predicate, cb.equal(root.get("type"), type));

            if (priority != null)
                predicate = cb.and(predicate, cb.equal(root.get("priority"), priority));

            if (start != null)
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("createdAt"), start));

            if (end != null)
                predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("createdAt"), end));

            return predicate;
        };
    }
}