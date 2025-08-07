package com.prasoon.workforcemgmtapplication.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskActivity {
    private Long id;
    private Long taskId;
    private String activityDescription;
    private String performedBy;
    private Long performedAt;
}
