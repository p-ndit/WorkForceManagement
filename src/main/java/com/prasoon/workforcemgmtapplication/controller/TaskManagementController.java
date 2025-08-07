package com.prasoon.workforcemgmtapplication.controller;

import com.prasoon.workforcemgmtapplication.dto.*;
import com.prasoon.workforcemgmtapplication.dto.taskDtos.TaskDetailsDto;
import com.prasoon.workforcemgmtapplication.exception.StatusCode;
import com.prasoon.workforcemgmtapplication.model.TaskComment;
import com.prasoon.workforcemgmtapplication.model.enums.Priority;
import com.prasoon.workforcemgmtapplication.model.response.Response;
import com.prasoon.workforcemgmtapplication.model.response.ResponseStatus;
import com.prasoon.workforcemgmtapplication.service.TaskManagementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task-mgmt")
public class TaskManagementController {

    private final TaskManagementService taskManagementService;

    public TaskManagementController(TaskManagementService taskManagementService) {
        this.taskManagementService = taskManagementService;
    }

    @GetMapping("/{id}")
    public Response<TaskManagementDto> getTaskById(@PathVariable Long id) {
        return new Response<>(taskManagementService.findTaskById(id));
    }

    @PostMapping("/create")
    public Response<List<TaskManagementDto>> createTasks(@RequestBody TaskCreateRequest request) {
        return new Response<>(taskManagementService.createTasks(request));
    }

    @PostMapping("/update")
    public Response<List<TaskManagementDto>> updateTasks(@RequestBody UpdateTaskRequest request) {
        return new Response<>(taskManagementService.updateTasks(request));
    }

    @PostMapping("/assign-by-ref")
    public Response<String> assignByReference(@RequestBody AssignByReferenceRequest request) {
        return new Response<>(taskManagementService.assignByReference(request));
    }

    @PostMapping("/fetch-by-date/v2")
    public Response<List<TaskManagementDto>> fetchByDate(@RequestBody TaskFetchByDateRequest request) {
        return new Response<>(taskManagementService.fetchTasksByDate(request));
    }

    @PatchMapping("/tasks/priority")
    public Response<TaskManagementDto> updatePriority(@RequestBody UpdatePriorityRequest request) {
        return new Response<>(taskManagementService.updatePriority(request), null,
                new ResponseStatus(StatusCode.SUCCESS.getCode(), "Priority updated successfully"));
    }

    @GetMapping("/tasks/priority/{priority}")
    public Response<List<TaskManagementDto>> getTasksByPriority(@PathVariable Priority priority) {
        return new Response<>(taskManagementService.getTasksByPriority(priority), null,
                new ResponseStatus(StatusCode.SUCCESS.getCode(), "Tasks fetched successfully"));
    }

    /**
     * Feature 3 - Add comment to a task
     */
    @PostMapping("/{taskId}/comments")
    public Response<String> addComment(@PathVariable Long taskId, @RequestBody TaskComment comment) {
        taskManagementService.addComment(taskId, comment);
        return new Response<>("Comment added successfully.", null,
                new ResponseStatus(StatusCode.SUCCESS.getCode(), "Comment added successfully"));
    }

    /**
     * Feature 3 - Get full task details (task info + comments + activities)
     */
    @GetMapping("/{taskId}/details")
    public Response<TaskDetailsDto> getTaskDetails(@PathVariable Long taskId) {
        TaskDetailsDto details = taskManagementService.getTaskDetail(taskId);
        return new Response<>(details, null,
                new ResponseStatus(StatusCode.SUCCESS.getCode(), "Task details fetched successfully"));
    }
}
