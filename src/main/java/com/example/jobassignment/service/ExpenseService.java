package com.example.jobassignment.service;

import com.example.jobassignment.dto.request.ExpenseRequestDto;
import com.example.jobassignment.dto.response.ExpenseResponseDto;
import com.example.jobassignment.dto.response.SummaryResponseDto;
import org.springframework.data.domain.Page;

public interface ExpenseService {

    ExpenseResponseDto createExpense(ExpenseRequestDto requestDto);

    Page<ExpenseResponseDto> getAllExpenses(int page, int size, String month, Long categoryId);

    ExpenseResponseDto getExpenseById(Long id);

    ExpenseResponseDto updateExpense(Long id, ExpenseRequestDto requestDto);

    void deleteExpense(Long id);

    SummaryResponseDto getSummary(String month);
}
