package com.devtrack.board.api;

import java.util.List;

/**
 * Read-only view of a Kanban board column mapped to an issue status.
 */
public record BoardColumnDto(
        Long id,
        Long statusId,
        String name,
        int sortOrder,
        Integer wipLimit,
        List<BoardCardDto> cards
) {
    public BoardColumnDto {
        cards = cards == null ? List.of() : List.copyOf(cards);
    }
}
