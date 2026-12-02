package com.devtrack.board.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for moving a Kanban card to a target column and position.
 */
public record MoveCardRequest(
        @NotNull(message = "Column ID is required")
        Long columnId,

        @Min(value = 0, message = "Position must be 0 or greater")
        int position,

        @NotNull(message = "Version is required")
        Long version
) {
}
