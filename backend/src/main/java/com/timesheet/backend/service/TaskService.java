package com.timesheet.backend.service;

import com.timesheet.backend.dto.TaskRequest;
import com.timesheet.backend.dto.AssignmentSubmitRequest;
import com.timesheet.backend.entity.Assignment;
import com.timesheet.backend.entity.Task;
import com.timesheet.backend.entity.User;
import com.timesheet.backend.repository.AssignmentRepository;
import com.timesheet.backend.repository.TaskRepository;
import com.timesheet.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    // Create a new task (Admin)
    public Task createTask(TaskRequest request, String adminEmail) {

        // Find admin user
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // Create task
        Task task = new Task();
        task.setName(request.getName());
        task.setDescription(request.getDescription());
        task.setCreatedBy(admin);
        task.setStatus(Task.TaskStatus.PENDING);

        // Save task first to get ID
        Task savedTask = taskRepository.save(task);

        // Create assignments for each contributor
        for (TaskRequest.AssignmentRequest ar : request.getAssignments()) {
            User contributor = userRepository.findById(ar.getContributorId())
                    .orElseThrow(() -> new RuntimeException("Contributor not found"));

            Assignment assignment = new Assignment();
            assignment.setTask(savedTask);
            assignment.setContributor(contributor);
            assignment.setEstimatedHours(ar.getEstimatedHours());
            assignment.setStatus(Assignment.AssignmentStatus.PENDING);

            assignmentRepository.save(assignment);
        }

        return savedTask;
    }

    // Get all tasks (Admin)
    public List<Task> getAllTasks() {
        return taskRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get task by ID
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    // Get assignments for a contributor
    public List<Assignment> getMyAssignments(String email) {
        User contributor = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return assignmentRepository.findByContributor(contributor);
    }

    // Submit actual hours (Contributor)
    public Assignment submitActualHours(Long assignmentId,
                                        AssignmentSubmitRequest request,
                                        String email) {

        // Find assignment
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        // Make sure this contributor owns this assignment
        if (!assignment.getContributor().getEmail().equals(email)) {
            throw new RuntimeException("Not authorized!");
        }

        // Update assignment
        assignment.setActualHours(request.getActualHours());
        assignment.setNote(request.getNote());
        assignment.setStatus(Assignment.AssignmentStatus.SUBMITTED);
        assignment.setSubmittedAt(LocalDateTime.now());

        Assignment saved = assignmentRepository.save(assignment);

        // Check if ALL assignments for this task are submitted
        checkAndCompleteTask(assignment.getTask().getId());

        return saved;
    }

    // Check if task is complete
    private void checkAndCompleteTask(Long taskId) {
        List<Assignment> assignments = assignmentRepository
                .findByTaskId(taskId);

        // Check if ALL are submitted
        boolean allSubmitted = assignments.stream()
                .allMatch(a -> a.getStatus()
                        == Assignment.AssignmentStatus.SUBMITTED);

        if (allSubmitted) {
            Task task = taskRepository.findById(taskId)
                    .orElseThrow();
            task.setStatus(Task.TaskStatus.COMPLETE);
            taskRepository.save(task);
        }
    }

    // Get all contributors (Admin)
    public List<User> getAllContributors() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.CONTRIBUTOR)
                .toList();
    }
}