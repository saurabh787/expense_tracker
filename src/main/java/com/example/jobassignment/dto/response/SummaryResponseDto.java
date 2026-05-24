package com.example.jobassignment.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

@Builder
public record SummaryResponseDto(
        String month,
        BigDecimal total,
        List<CategorySummaryDto> byCategory
) {
}
