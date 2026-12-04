package com.devtrack.board.service;

import com.devtrack.board.api.BoardCardDto;
import com.devtrack.board.api.BoardDto;
import com.devtrack.board.api.MoveCardRequest;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoardServiceImplTest {

    @Test
    void boardService_ShouldReturnSampleBoardAndMoveCard() {
        BoardServiceImpl service = new BoardServiceImpl();

        BoardDto board = service.getBoard(1L);
        assertThat(board.projectId()).isEqualTo(1L);
        assertThat(board.columns()).hasSize(4);

        BoardCardDto moved = service.moveCard(1L, new MoveCardRequest(2L, 1, 1L));
        assertThat(moved.columnId()).isEqualTo(2L);
        assertThat(moved.position()).isEqualTo(1);
        assertThat(moved.version()).isEqualTo(2L);

        MoveCardRequest staleRequest = new MoveCardRequest(3L, 0, 1L);
        assertThatThrownBy(() -> service.moveCard(1L, staleRequest))
                .isInstanceOf(ConflictException.class);

        MoveCardRequest missingCardRequest = new MoveCardRequest(2L, 0, 1L);
        assertThatThrownBy(() -> service.moveCard(999L, missingCardRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
