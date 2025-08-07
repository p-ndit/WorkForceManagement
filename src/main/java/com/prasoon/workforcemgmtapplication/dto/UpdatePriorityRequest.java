package com.prasoon.workforcemgmtapplication.dto;

import com.prasoon.workforcemgmtapplication.model.enums.Priority;
import lombok.Data;

@Data
public class UpdatePriorityRequest {
    private Long taskId;
    private Priority priority;
}
