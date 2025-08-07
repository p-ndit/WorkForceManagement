package com.prasoon.workforcemgmtapplication.model;

import com.prasoon.workforcemgmtapplication.model.enums.Priority;
import com.prasoon.workforcemgmtapplication.model.enums.ReferenceType;
import com.prasoon.workforcemgmtapplication.model.enums.Task;
import com.prasoon.workforcemgmtapplication.model.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskManagement {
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
