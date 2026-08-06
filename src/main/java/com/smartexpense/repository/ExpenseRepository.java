package com.smartexpense.repository;

import com.smartexpense.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    Page<Expense> findByUserId(Long userId, Pageable pageable);

    List<Expense> findByUserId(Long userId);

    Page<Expense> findByUserIdAndCategoryId(Long userId, Long categoryId, Pageable pageable);

    List<Expense> findByUserIdAndCategoryId(Long userId, Long categoryId);

    Page<Expense> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    List<Expense> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    List<Expense> findByUserIdAndDateBetweenAndCategoryId(Long userId, LocalDate startDate, LocalDate endDate, Long categoryId);

    List<Expense> findByUserIdAndCategoryName(Long userId, String categoryName);

    Page<Expense> findByUserIdAndTitleContainingIgnoreCase(Long userId, String title, Pageable pageable);

    List<Expense> findByTitleContaining(String title);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByUserIdAndDateBetween(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    long countByUserId(Long userId);
}