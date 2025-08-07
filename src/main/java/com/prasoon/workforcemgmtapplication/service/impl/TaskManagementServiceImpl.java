package com.prasoon.workforcemgmtapplication.service.impl;

import com.prasoon.workforcemgmtapplication.dto.*;
import com.prasoon.workforcemgmtapplication.dto.taskDtos.TaskActivityDto;
import com.prasoon.workforcemgmtapplication.dto.taskDtos.TaskCommentDto;
import com.prasoon.workforcemgmtapplication.dto.taskDtos.TaskDetailsDto;
import com.prasoon.workforcemgmtapplication.exception.ResourceNotFoundException;
import com.prasoon.workforcemgmtapplication.mapper.ITaskManagementMapper;
import com.prasoon.workforcemgmtapplication.model.TaskActivity;
import com.prasoon.workforcemgmtapplication.model.TaskComment;
import com.prasoon.workforcemgmtapplication.model.TaskManagement;
import com.prasoon.workforcemgmtapplication.model.enums.Priority;
import com.prasoon.workforcemgmtapplication.model.enums.Task;
import com.prasoon.workforcemgmtapplication.model.enums.TaskStatus;
import com.prasoon.workforcemgmtapplication.repository.TaskActivityRepository;
import com.prasoon.workforcemgmtapplication.repository.TaskCommentRepository;
import com.prasoon.workforcemgmtapplication.repository.TaskRepository;
import com.prasoon.workforcemgmtapplication.service.TaskManagementService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final TaskActivityRepository taskActivityRepository;
    private final TaskCommentRepository taskCommentRepository;
    private final ITaskManagementMapper taskMapper;

    public TaskManagementServiceImpl(TaskRepository taskRepository,
                                     TaskActivityRepository taskActivityRepository,
                                     TaskCommentRepository taskCommentRepository,
                                     ITaskManagementMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskActivityRepository = taskActivityRepository;
        this.taskCommentRepository = taskCommentRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }

    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest request) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : request.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");

            TaskManagement savedTask = taskRepository.save(newTask);
            createdTasks.add(savedTask);

            // Log activity
            logActivity(savedTask.getId(), "Task created", "SYSTEM");
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest request) {
        List<TaskManagement> updatedTasks = new ArrayList<>();

        for (UpdateTaskRequest.RequestItem item : request.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));

            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
                logActivity(task.getId(), "Status changed to " + item.getTaskStatus(), "SYSTEM");
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
                logActivity(task.getId(), "Description updated", "SYSTEM");
            }
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());
        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(request.getReferenceId(), request.getReferenceType());

        for (Task taskType : applicableTasks) {
            List<TaskManagement> tasksOfType = existingTasks.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED)
                    .collect(Collectors.toList());

            if (!tasksOfType.isEmpty()) {
                TaskManagement taskToAssign = tasksOfType.get(0);
                taskToAssign.setAssigneeId(request.getAssigneeId());
                taskRepository.save(taskToAssign);
                logActivity(taskToAssign.getId(), "Assigned to user " + request.getAssigneeId(), "SYSTEM");

                for (int i = 1; i < tasksOfType.size(); i++) {
                    TaskManagement duplicateTask = tasksOfType.get(i);
                    duplicateTask.setStatus(TaskStatus.CANCELLED);
                    taskRepository.save(duplicateTask);
                    logActivity(duplicateTask.getId(), "Cancelled duplicate task", "SYSTEM");
                }
            } else {
                TaskManagement newTask = new TaskManagement();
                newTask.setReferenceId(request.getReferenceId());
                newTask.setReferenceType(request.getReferenceType());
                newTask.setTask(taskType);
                newTask.setAssigneeId(request.getAssigneeId());
                newTask.setStatus(TaskStatus.ASSIGNED);
                TaskManagement savedTask = taskRepository.save(newTask);
                logActivity(savedTask.getId(), "New task assigned", "SYSTEM");
            }
        }
        return "Tasks assigned successfully for reference " + request.getReferenceId();
    }

    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());
        List<TaskManagement> filteredTasks = tasks.stream()
                .filter(task ->
                        (task.getTaskDeadlineTime() >= request.getStartDate() &&
                                task.getTaskDeadlineTime() <= request.getEndDate() &&
                                task.getStatus() != TaskStatus.CANCELLED) ||
                                (task.getTaskDeadlineTime() < request.getStartDate() &&
                                        task.getStatus() != TaskStatus.COMPLETED &&
                                        task.getStatus() != TaskStatus.CANCELLED)
                )
                .collect(Collectors.toList());
        return taskMapper.modelListToDtoList(filteredTasks);
    }

    @Override
    public TaskManagementDto updatePriority(UpdatePriorityRequest request) {
        TaskManagement task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + request.getTaskId()));

        task.setPriority(request.getPriority());
        TaskManagement updatedTask = taskRepository.save(task);
        logActivity(updatedTask.getId(), "Priority updated to " + request.getPriority(), "SYSTEM");

        return taskMapper.modelToDto(updatedTask);
    }

    @Override
    public List<TaskManagementDto> getTasksByPriority(Priority priority) {
        List<TaskManagement> tasks = taskRepository.findAll().stream()
                .filter(task -> task.getPriority() == priority)
                .collect(Collectors.toList());
        return taskMapper.modelListToDtoList(tasks);
    }

    @Override
    public void addComment(Long taskId, TaskComment comment) {
        taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        comment.setTaskId(taskId);
        comment.setCommentedAt(System.currentTimeMillis());
        taskCommentRepository.save(comment);

        logActivity(taskId, "Comment added: " + comment.getCommentText(), comment.getCommentedBy());
    }

    @Override
    public TaskDetailsDto getTaskDetail(Long taskId) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        TaskDetailsDto details = new TaskDetailsDto();
        details.setTask(taskMapper.modelToDto(task));

        List<TaskCommentDto> comments = taskCommentRepository.findByTaskId(taskId).stream()
                .map(c -> new TaskCommentDto(
                        c.getCommentedBy(),
                        c.getCommentText(),
                        toLocalDateTime(c.getCommentedAt())
                ))
                .collect(Collectors.toList());

        List<TaskActivityDto> activities = taskActivityRepository.findByTaskId(taskId).stream()
                .map(a -> new TaskActivityDto(
                        a.getActivityDescription(),
                        toLocalDateTime(a.getPerformedAt())
                ))
                .collect(Collectors.toList());

        details.setComments(comments);
        details.setActivities(activities);

        return details;
    }

    private void logActivity(Long taskId, String description, String performedBy) {
        TaskActivity activity = new TaskActivity();
        activity.setTaskId(taskId);
        activity.setActivityDescription(description);
        activity.setPerformedBy(performedBy);
        activity.setPerformedAt(System.currentTimeMillis());
        taskActivityRepository.save(activity);
    }

    private LocalDateTime toLocalDateTime(Long millis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
    }
}
