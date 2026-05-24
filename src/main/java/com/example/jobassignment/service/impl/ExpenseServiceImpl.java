package com.example.jobassignment.service.impl;

import com.example.jobassignment.dto.request.ExpenseRequestDto;
import com.example.jobassignment.dto.response.CategorySummaryDto;
import com.example.jobassignment.dto.response.ExpenseResponseDto;
import com.example.jobassignment.dto.response.SummaryResponseDto;
import com.example.jobassignment.entity.Category;
import com.example.jobassignment.entity.Expense;
import com.example.jobassignment.exception.BadRequestException;
import com.example.jobassignment.exception.ResourceNotFoundException;
import com.example.jobassignment.repository.CategoryRepository;
import com.example.jobassignment.repository.ExpenseRepository;
import com.example.jobassignment.service.ExpenseService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public ExpenseResponseDto createExpense(ExpenseRequestDto requestDto) {
        validateExpenseDate(requestDto.date());
        Category category = getCategoryById(requestDto.categoryId());

        Expense savedExpense = expenseRepository.save(Expense.builder()
                .description(requestDto.description().trim())
                .amount(requestDto.amount())
                .date(requestDto.date())
                .category(category)
                .build());
        return toExpenseResponse(savedExpense);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponseDto> getAllExpenses(int page, int size, String month, Long categoryId) {
        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by(
                Sort.Order.desc("date"),
                Sort.Order.desc("id")
        ));

        return findExpenses(month, categoryId, pageable).map(this::toExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponseDto getExpenseById(Long id) {
        return toExpenseResponse(getExpenseEntityById(id));
    }

    @Override
    public ExpenseResponseDto updateExpense(Long id, ExpenseRequestDto requestDto) {
        Expense expense = getExpenseEntityById(id);
        validateExpenseDate(requestDto.date());
        Category category = getCategoryById(requestDto.categoryId());

        expense.setDescription(requestDto.description().trim());
        expense.setAmount(requestDto.amount());
        expense.setDate(requestDto.date());
        expense.setCategory(category);

        return toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    public void deleteExpense(Long id) {
        Expense expense = getExpenseEntityById(id);
        expenseRepository.delete(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public SummaryResponseDto getSummary(String month) {
        if (month == null || month.isBlank()) {
            throw new BadRequestException("Month is required in yyyy-MM format");
        }

        YearMonth yearMonth = parseMonth(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Expense> expenses = expenseRepository.findByDateBetweenOrderByDateDescIdDesc(startDate, endDate);
        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Long, List<Expense>> expensesByCategory = expenses.stream()
                .collect(java.util.stream.Collectors.groupingBy(expense -> expense.getCategory().getId()));

        List<CategorySummaryDto> byCategory = expensesByCategory.values().stream()
                .map(categoryExpenses -> {
                    Expense firstExpense = categoryExpenses.get(0);
                    BigDecimal categoryTotal = categoryExpenses.stream()
                            .map(Expense::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return CategorySummaryDto.builder()
                            .categoryId(firstExpense.getCategory().getId())
                            .categoryName(firstExpense.getCategory().getName())
                            .total(categoryTotal)
                            .build();
                })
                .sorted(Comparator.comparing(CategorySummaryDto::total).reversed()
                        .thenComparing(CategorySummaryDto::categoryName))
                .toList();

        return SummaryResponseDto.builder()
                .month(yearMonth.toString())
                .total(total)
                .byCategory(byCategory)
                .build();
    }

    private Page<Expense> findExpenses(String month, Long categoryId, Pageable pageable) {
        if (categoryId != null) {
            getCategoryById(categoryId);
        }

        if (month != null && !month.isBlank() && categoryId != null) {
            YearMonth yearMonth = parseMonth(month);
            return expenseRepository.findByDateBetweenAndCategoryIdOrderByDateDescIdDesc(
                    yearMonth.atDay(1),
                    yearMonth.atEndOfMonth(),
                    categoryId,
                    pageable
            );
        }

        if (month != null && !month.isBlank()) {
            YearMonth yearMonth = parseMonth(month);
            return expenseRepository.findByDateBetweenOrderByDateDescIdDesc(
                    yearMonth.atDay(1),
                    yearMonth.atEndOfMonth(),
                    pageable
            );
        }

        if (categoryId != null) {
            return expenseRepository.findByCategoryIdOrderByDateDescIdDesc(categoryId, pageable);
        }

        return expenseRepository.findAllByOrderByDateDescIdDesc(pageable);
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page must be 0 or greater");
        }
        if (size < 1) {
            throw new BadRequestException("Size must be at least 1");
        }
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException exception) {
            throw new BadRequestException("Month must be in yyyy-MM format");
        }
    }

    private Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private Expense getExpenseEntityById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
    }

    private void validateExpenseDate(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new BadRequestException("Future dates are not allowed. Use today or a previous date.");
        }
    }

    private ExpenseResponseDto toExpenseResponse(Expense expense) {
        return ExpenseResponseDto.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .categoryId(expense.getCategory().getId())
                .categoryName(expense.getCategory().getName())
                .build();
    }
}
