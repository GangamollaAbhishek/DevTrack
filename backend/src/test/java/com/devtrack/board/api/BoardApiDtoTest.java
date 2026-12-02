package com.devtrack.board.api;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for DTOs in {@code com.devtrack.board.api}.
 */
class BoardApiDtoTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void boardDtos_ShouldExposeColumnsAndCardsAndDefaultNullCollections() {
        BoardCardDto card = new BoardCardDto(100L, "DT-1", "Setup DB", "High", 2L, 5, 11L, 0, 1L);
        BoardColumnDto column = new BoardColumnDto(11L, 1L, "TO DO", 1, 5, List.of(card));
        BoardDto board = new BoardDto(1L, 10L, "DevTrack Board", List.of(column));

        BoardColumnDto emptyColumn = new BoardColumnDto(12L, 2L, "DONE", 4, null, null);
        BoardDto emptyBoard = new BoardDto(2L, 10L, "Empty Board", null);

        assertThat(board.columns()).containsExactly(column);
        assertThat(column.cards()).containsExactly(card);
        assertThat(card.version()).isEqualTo(1L);
        assertThat(emptyColumn.cards()).isEmpty();
        assertThat(emptyBoard.columns()).isEmpty();
    }

    @Test
    void moveCardRequest_ShouldValidateRequiredFields() {
        MoveCardRequest valid = new MoveCardRequest(11L, 0, 1L);
        MoveCardRequest invalid = new MoveCardRequest(null, -1, null);

        assertThat(validator.validate(valid)).isEmpty();
        assertThat(validator.validate(invalid)).hasSize(3);
    }
}
