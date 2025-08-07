package com.prasoon.workforcemgmtapplication.repository;

import com.prasoon.workforcemgmtapplication.model.TaskActivity;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryTaskActivityRepository implements TaskActivityRepository{
    private final Map<Long, TaskActivity> activityStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    @Override
    public TaskActivity save(TaskActivity activity) {
        if (activity.getId() == null) {
            activity.setId(idCounter.incrementAndGet());
        }
        activityStore.put(activity.getId(), activity);
        return activity;
    }

    @Override
    public List<TaskActivity> findByTaskId(Long taskId) {
        return activityStore.values().stream()
                .filter(a -> a.getTaskId().equals(taskId))
                .sorted(Comparator.comparing(TaskActivity:: getPerformedAt))
                .collect(Collectors.toList());
    }
}
