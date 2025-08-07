package com.prasoon.workforcemgmtapplication.repository;

import com.prasoon.workforcemgmtapplication.model.TaskComment;

import java.util.List;

public interface TaskCommentRepository {
    TaskComment save(TaskComment comment);
    List<TaskComment> findByTaskId(Long taskId);
}
