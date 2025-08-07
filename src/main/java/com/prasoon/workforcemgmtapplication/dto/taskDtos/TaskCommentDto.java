package com.prasoon.workforcemgmtapplication.dto.taskDtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskCommentDto {
    private String author;
    private String message;
    private LocalDateTime createdAt;
}
