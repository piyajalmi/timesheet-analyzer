package com.timesheet.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class TaskRequest {
    private String name;
    private String description;
    private List<AssignmentRequest> assignments;

    @Data
    public static class AssignmentRequest {
        private Long contributorId;
        private Double estimatedHours;
    }
}