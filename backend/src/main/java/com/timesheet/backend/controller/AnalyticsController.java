package com.timesheet.backend.controller;

import com.timesheet.backend.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // Risk ranked tasks
    @GetMapping("/tasks")
    public ResponseEntity<List<Map<String, Object>>> getRankedTasks(
            @RequestParam(defaultValue = "30") double threshold) {
        return ResponseEntity.ok(
                analyticsService.getRankedTasks(threshold));
    }

    // Contributor risk panel
    @GetMapping("/contributors")
    public ResponseEntity<List<Map<String, Object>>> getContributorStats(
            @RequestParam(defaultValue = "30") double threshold) {
        return ResponseEntity.ok(
                analyticsService.getContributorStats(threshold));
    }

    // Summary stats
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummaryStats(
            @RequestParam(defaultValue = "30") double threshold) {
        return ResponseEntity.ok(
                analyticsService.getSummaryStats(threshold));
    }
}