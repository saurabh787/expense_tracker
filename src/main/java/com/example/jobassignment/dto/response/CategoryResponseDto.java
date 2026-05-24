package com.example.jobassignment.dto.response;

import lombok.Builder;

@Builder
public record CategoryResponseDto(
        Long id,
        String name
) {
}
