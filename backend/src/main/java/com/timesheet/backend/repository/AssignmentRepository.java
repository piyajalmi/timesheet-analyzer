package com.timesheet.backend.repository;

import com.timesheet.backend.entity.Assignment;
import com.timesheet.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByContributor(User contributor);
    List<Assignment> findByTaskId(Long taskId);
}