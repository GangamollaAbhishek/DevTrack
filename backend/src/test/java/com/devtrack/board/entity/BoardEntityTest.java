package com.devtrack.board.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class BoardEntityTest {

    @Test
    void boardAndColumn_ShouldInitializeFieldsAndTimestamp() {
        Board board = Board.builder()
                .id(1L)
                .projectId(10L)
                .name("Main Board")
                .build();
        board.onCreate();

        assertThat(board.getProjectId()).isEqualTo(10L);
        assertThat(board.getName()).isEqualTo("Main Board");
        assertThat(board.getCreatedAt()).isNotNull();

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        board.setCreatedAt(fixed);
        board.onCreate();
        assertThat(board.getCreatedAt()).isEqualTo(fixed);

        BoardColumn column = BoardColumn.builder()
                .id(2L)
                .boardId(1L)
                .statusId(3L)
                .name("IN PROGRESS")
                .sortOrder(2)
                .wipLimit(5)
                .build();

        assertThat(column.getBoardId()).isEqualTo(1L);
        assertThat(column.getStatusId()).isEqualTo(3L);
        assertThat(column.getSortOrder()).isEqualTo(2);
        assertThat(column.getWipLimit()).isEqualTo(5);
    }
}
