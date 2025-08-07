package com.prasoon.workforcemgmtapplication.dto.taskDtos;

import com.prasoon.workforcemgmtapplication.dto.TaskManagementDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDetailsDto {
    private TaskManagementDto task;
    private List<TaskCommentDto> comments;
    private List<TaskActivityDto> activities;
}
