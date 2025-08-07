package com.prasoon.workforcemgmtapplication.repository;

import com.prasoon.workforcemgmtapplication.model.TaskComment;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryTaskCommentRepository implements TaskCommentRepository {
    private final Map<Long, TaskComment> commentStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    @Override
    public TaskComment save(TaskComment comment) {
        if (comment.getId() == null) {
            comment.setId(idCounter.incrementAndGet());
        }
        commentStore.put(comment.getId(), comment);
        return comment;
    }

    @Override
    public List<TaskComment> findByTaskId(Long taskId) {
        return commentStore.values().stream()
                .filter(c -> c.getTaskId().equals(taskId))
                .sorted(Comparator.comparing(TaskComment::getCommentedAt))
                .collect(Collectors.toList());
    }
}
