package com.prasoon.workforcemgmtapplication.repository;

import com.prasoon.workforcemgmtapplication.model.TaskActivity;

import java.util.List;

public interface TaskActivityRepository {
    TaskActivity save(TaskActivity activity);
    List<TaskActivity> findByTaskId(Long taskId);
}
