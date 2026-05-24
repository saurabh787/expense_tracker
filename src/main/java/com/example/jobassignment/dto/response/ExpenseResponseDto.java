package com.example.jobassignment.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record ExpenseResponseDto(
        Long id,
        String description,
        BigDecimal amount,
        LocalDate date,
        Long categoryId,
        String categoryName
) {
}
