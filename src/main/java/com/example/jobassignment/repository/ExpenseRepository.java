package com.example.jobassignment.repository;

import com.example.jobassignment.entity.Expense;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    boolean existsByCategoryId(Long categoryId);

    Page<Expense> findAllByOrderByDateDescIdDesc(Pageable pageable);

    List<Expense> findByDateBetweenOrderByDateDescIdDesc(LocalDate startDate, LocalDate endDate);
    Page<Expense> findByDateBetweenOrderByDateDescIdDesc(LocalDate startDate, LocalDate endDate, Pageable pageable);

    List<Expense> findByCategoryIdOrderByDateDescIdDesc(Long categoryId);
    Page<Expense> findByCategoryIdOrderByDateDescIdDesc(Long categoryId, Pageable pageable);

    List<Expense> findByDateBetweenAndCategoryIdOrderByDateDescIdDesc(
            LocalDate startDate,
            LocalDate endDate,
            Long categoryId
    );

    Page<Expense> findByDateBetweenAndCategoryIdOrderByDateDescIdDesc(
            LocalDate startDate,
            LocalDate endDate,
            Long categoryId,
            Pageable pageable
    );
}
