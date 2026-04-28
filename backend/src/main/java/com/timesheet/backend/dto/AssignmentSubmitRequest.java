package com.timesheet.backend.dto;

import lombok.Data;

@Data
public class AssignmentSubmitRequest {
    private Double actualHours;
    private String note;
}