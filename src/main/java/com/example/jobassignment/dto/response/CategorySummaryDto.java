package com.example.jobassignment.dto.response;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record CategorySummaryDto(
        Long categoryId,
        String categoryName,
        BigDecimal total
) {
}
