package com.timesheet.backend.service;

import com.timesheet.backend.entity.Assignment;
import com.timesheet.backend.entity.Task;
import com.timesheet.backend.entity.User;
import com.timesheet.backend.repository.AssignmentRepository;
import com.timesheet.backend.repository.TaskRepository;
import com.timesheet.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final TaskRepository taskRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    // ─── Task Analytics ───────────────────────────────

    public List<Map<String, Object>> getRankedTasks(double threshold) {

        // Get only COMPLETE tasks
        List<Task> completeTasks = taskRepository.findAll().stream()
                .filter(t -> t.getStatus() == Task.TaskStatus.COMPLETE)
                .toList();

        // Get contributor stats for suspicion detection
        Map<Long, Double> contributorAvgVariance =
                getContributorAvgVarianceMap();

        // Calculate team average variance
        double teamAvg = contributorAvgVariance.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Task task : completeTasks) {
            List<Assignment> assignments =
                    assignmentRepository.findByTaskId(task.getId());

            // Total estimate + actual
            double totalEstimate = assignments.stream()
                    .mapToDouble(Assignment::getEstimatedHours)
                    .sum();

            double totalActual = assignments.stream()
                    .mapToDouble(a -> a.getActualHours() != null
                            ? a.getActualHours() : 0)
                    .sum();

            // Task variance %
            double taskVariance = totalEstimate == 0 ? 0 :
                    ((totalActual - totalEstimate) / totalEstimate) * 100;

            // Find suspicious contributors on this task
            List<Map<String, Object>> contributorDetails = new ArrayList<>();
            int suspiciousCount = 0;

            for (Assignment a : assignments) {
                Long cId = a.getContributor().getId();
                double personalAvg = contributorAvgVariance
                        .getOrDefault(cId, 0.0);
                double deviation = personalAvg - teamAvg;
                boolean isSuspicious = deviation > threshold;
                if (isSuspicious) suspiciousCount++;

                Map<String, Object> cd = new HashMap<>();
                cd.put("id", cId);
                cd.put("name", a.getContributor().getName());
                cd.put("estimatedHours", a.getEstimatedHours());
                cd.put("actualHours", a.getActualHours());
                cd.put("variancePercent", a.getVariancePercent());
                cd.put("isSuspicious", isSuspicious);
                contributorDetails.add(cd);
            }

            // Risk score formula
            double riskScore = (taskVariance * 0.6)
                    + (suspiciousCount * threshold * 0.4);

            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("id", task.getId());
            taskMap.put("name", task.getName());
            taskMap.put("description", task.getDescription());
            taskMap.put("status", task.getStatus());
            taskMap.put("totalEstimate", totalEstimate);
            taskMap.put("totalActual", totalActual);
            taskMap.put("taskVariance", Math.round(taskVariance * 10.0) / 10.0);
            taskMap.put("riskScore", Math.round(riskScore * 10.0) / 10.0);
            taskMap.put("isFlagged", taskVariance > threshold);
            taskMap.put("contributors", contributorDetails);
            taskMap.put("createdAt", task.getCreatedAt());

            result.add(taskMap);
        }

        // Sort by risk score descending
        result.sort((a, b) -> Double.compare(
                (Double) b.get("riskScore"),
                (Double) a.get("riskScore")));

        return result;
    }

    // ─── Contributor Analytics ─────────────────────────

    public List<Map<String, Object>> getContributorStats(double threshold) {

        // Get all contributors
        List<User> contributors = userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.CONTRIBUTOR)
                .toList();

        // Get avg variance per contributor
        Map<Long, Double> avgVarianceMap = getContributorAvgVarianceMap();

        // Team average
        double teamAvg = avgVarianceMap.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0);

        List<Map<String, Object>> result = new ArrayList<>();

        for (User contributor : contributors) {
            List<Assignment> assignments = assignmentRepository
                    .findByContributor(contributor);

            // Only submitted assignments
            List<Assignment> submitted = assignments.stream()
                    .filter(a -> a.getStatus()
                            == Assignment.AssignmentStatus.SUBMITTED)
                    .toList();

            if (submitted.isEmpty()) continue;

            double personalAvg = avgVarianceMap
                    .getOrDefault(contributor.getId(), 0.0);
            double deviation = personalAvg - teamAvg;
            boolean isSuspicious = deviation > threshold;

            Map<String, Object> cm = new HashMap<>();
            cm.put("id", contributor.getId());
            cm.put("name", contributor.getName());
            cm.put("email", contributor.getEmail());
            cm.put("totalTasks", submitted.size());
            cm.put("personalAvgVariance",
                    Math.round(personalAvg * 10.0) / 10.0);
            cm.put("teamAvgVariance",
                    Math.round(teamAvg * 10.0) / 10.0);
            cm.put("deviation",
                    Math.round(deviation * 10.0) / 10.0);
            cm.put("isSuspicious", isSuspicious);

            result.add(cm);
        }

        // Sort by deviation descending
        result.sort((a, b) -> Double.compare(
                (Double) b.get("deviation"),
                (Double) a.get("deviation")));

        return result;
    }

    // ─── Summary Stats ─────────────────────────────────

    public Map<String, Object> getSummaryStats(double threshold) {
        List<Task> allTasks = taskRepository.findAll();
        List<Task> completeTasks = allTasks.stream()
                .filter(t -> t.getStatus() == Task.TaskStatus.COMPLETE)
                .toList();

        // Avg task variance
        double avgVariance = completeTasks.stream()
                .mapToDouble(t -> {
                    List<Assignment> as =
                            assignmentRepository.findByTaskId(t.getId());
                    double est = as.stream()
                            .mapToDouble(Assignment::getEstimatedHours)
                            .sum();
                    double act = as.stream()
                            .mapToDouble(a -> a.getActualHours() != null
                                    ? a.getActualHours() : 0)
                            .sum();
                    return est == 0 ? 0 :
                            ((act - est) / est) * 100;
                })
                .average()
                .orElse(0);

        // Overrun tasks
        long overrunCount = completeTasks.stream()
                .filter(t -> {
                    List<Assignment> as =
                            assignmentRepository.findByTaskId(t.getId());
                    double est = as.stream()
                            .mapToDouble(Assignment::getEstimatedHours)
                            .sum();
                    double act = as.stream()
                            .mapToDouble(a -> a.getActualHours() != null
                                    ? a.getActualHours() : 0)
                            .sum();
                    double variance = est == 0 ? 0 :
                            ((act - est) / est) * 100;
                    return variance > threshold;
                })
                .count();

        // Flagged contributors
        long flaggedContributors = getContributorStats(threshold)
                .stream()
                .filter(c -> (Boolean) c.get("isSuspicious"))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTasks", allTasks.size());
        stats.put("completeTasks", completeTasks.size());
        stats.put("pendingTasks", allTasks.size() - completeTasks.size());
        stats.put("overrunTasks", overrunCount);
        stats.put("avgVariance", Math.round(avgVariance * 10.0) / 10.0);
        stats.put("flaggedContributors", flaggedContributors);

        return stats;
    }

    // ─── Helper ────────────────────────────────────────

    private Map<Long, Double> getContributorAvgVarianceMap() {
        List<Assignment> allSubmitted = assignmentRepository.findAll()
                .stream()
                .filter(a -> a.getStatus()
                        == Assignment.AssignmentStatus.SUBMITTED
                        && a.getVariancePercent() != null)
                .toList();

        // Group by contributor ID
        Map<Long, List<Double>> grouped = allSubmitted.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getContributor().getId(),
                        Collectors.mapping(
                                Assignment::getVariancePercent,
                                Collectors.toList())));

        // Calculate average per contributor
        Map<Long, Double> avgMap = new HashMap<>();
        for (Map.Entry<Long, List<Double>> entry : grouped.entrySet()) {
            double avg = entry.getValue().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0);
            avgMap.put(entry.getKey(), avg);
        }

        return avgMap;
    }
}