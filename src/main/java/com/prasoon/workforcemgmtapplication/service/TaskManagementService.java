package com.prasoon.workforcemgmtapplication.service;

import com.prasoon.workforcemgmtapplication.dto.*;
import com.prasoon.workforcemgmtapplication.dto.taskDtos.TaskDetailsDto;
import com.prasoon.workforcemgmtapplication.model.TaskComment;
import com.prasoon.workforcemgmtapplication.model.enums.Priority;

import java.util.List;

public interface TaskManagementService {
    List<TaskManagementDto> createTasks(TaskCreateRequest request);
    List<TaskManagementDto> updateTasks(UpdateTaskRequest request);
    String assignByReference(AssignByReferenceRequest request);
    List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request);
    TaskManagementDto findTaskById(Long id);
    TaskManagementDto updatePriority(UpdatePriorityRequest request);
    List<TaskManagementDto> getTasksByPriority(Priority priority);


    // Method for implement Task Comments & Activity History
    void addComment(Long taskId, TaskComment comment);
    TaskDetailsDto getTaskDetail(Long taskId);
}
