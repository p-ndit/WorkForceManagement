package com.prasoon.workforcemgmtapplication.dto.taskDtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskActivityDto {
    private String description;
    private LocalDateTime timestamp;
}
