package com.devtrack.board.api;

import java.util.List;

/**
 * Read-only view of a project's Kanban board and its ordered status columns.
 */
public record BoardDto(
        Long id,
        Long projectId,
        String name,
        List<BoardColumnDto> columns
) {
    public BoardDto {
        columns = columns == null ? List.of() : List.copyOf(columns);
    }
}
