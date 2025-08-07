package com.prasoon.workforcemgmtapplication.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskComment {
    private Long id;
    private Long taskId;
    private String commentText;
    private String commentedBy;
    private Long commentedAt;
}
