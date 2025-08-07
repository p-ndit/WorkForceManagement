package com.prasoon.workforcemgmtapplication.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.prasoon.workforcemgmtapplication.model.enums.Priority;
import com.prasoon.workforcemgmtapplication.model.enums.ReferenceType;
import com.prasoon.workforcemgmtapplication.model.enums.Task;
import com.prasoon.workforcemgmtapplication.model.enums.TaskStatus;
import lombok.Data;

@Data
@JsonNaming (PropertyNamingStrategies.SnakeCaseStrategy.class)

public class TaskManagementDto {
    private Long id;
    private Long referenceId;
    private ReferenceType referenceType;
    private Task task;
    private String description;
    private TaskStatus status;
    private Long assigneeId;
    private Long taskDeadlineTime;
    private Priority priority;
}
