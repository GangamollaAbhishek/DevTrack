package com.devtrack.sprint.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request payload for creating or updating a sprint.
 */
public record SprintFormDto(
        @NotBlank(message = "Sprint name is required")
        @Size(min = 3, max = 60, message = "Sprint name must be between 3 and 60 characters")
        String name,

        @Size(max = 300, message = "Sprint goal must not exceed 300 characters")
        String goal,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate
) {
}
