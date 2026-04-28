package com.timesheet.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne
    @JoinColumn(name = "contributor_id", nullable = false)
    private User contributor;

    @Column(nullable = false)
    private Double estimatedHours;

    @Column
    private Double actualHours;

    @Column
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.PENDING;

    @Column
    private LocalDateTime submittedAt;

    public enum AssignmentStatus {
        PENDING,
        SUBMITTED
    }

    // Calculate individual variance
    public Double getVariancePercent() {
        if (actualHours == null || estimatedHours == null
            || estimatedHours == 0) return null;
        return ((actualHours - estimatedHours) / estimatedHours) * 100;
    }
}