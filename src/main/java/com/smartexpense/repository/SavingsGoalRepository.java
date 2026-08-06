package com.smartexpense.repository;

import com.smartexpense.entity.SavingsGoal;
import com.smartexpense.entity.SavingsGoal.GoalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {

    List<SavingsGoal> findByUserId(Long userId);

    List<SavingsGoal> findByUserIdAndStatus(Long userId, GoalStatus status);

    List<SavingsGoal> findByUserIdAndDeadlineBefore(Long userId, LocalDate deadline);
}
