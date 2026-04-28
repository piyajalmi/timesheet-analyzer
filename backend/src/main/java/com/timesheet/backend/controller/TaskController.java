package com.timesheet.backend.controller;

import com.timesheet.backend.dto.AssignmentSubmitRequest;
import com.timesheet.backend.dto.TaskRequest;
import com.timesheet.backend.entity.Assignment;
import com.timesheet.backend.entity.Task;
import com.timesheet.backend.entity.User;
import com.timesheet.backend.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService taskService;

    // Create task (Admin only)
    @PostMapping
    public ResponseEntity<Task> createTask(
            @RequestBody TaskRequest request,
            Authentication authentication) {

        String email = authentication.getName();
        Task task = taskService.createTask(request, email);
        return ResponseEntity.ok(task);
    }

    // Get all tasks (Admin)
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // Get task by ID
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    // Get my assignments (Contributor)
    @GetMapping("/my-assignments")
    public ResponseEntity<List<Assignment>> getMyAssignments(
            Authentication authentication) {

        String email = authentication.getName();
        return ResponseEntity.ok(taskService.getMyAssignments(email));
    }

    // Submit actual hours (Contributor)
    @PatchMapping("/assignments/{id}/submit")
    public ResponseEntity<Assignment> submitHours(
            @PathVariable Long id,
            @RequestBody AssignmentSubmitRequest request,
            Authentication authentication) {

        String email = authentication.getName();
        return ResponseEntity.ok(
                taskService.submitActualHours(id, request, email));
    }

    // Get all contributors (Admin)
    @GetMapping("/contributors")
    public ResponseEntity<List<User>> getContributors() {
        return ResponseEntity.ok(taskService.getAllContributors());
    }
}