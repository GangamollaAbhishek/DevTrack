package com.devtrack.board.api;

/**
 * Public contract of the Kanban Board module.
 */
public interface BoardService {

    /** Returns the project's Kanban board with ordered columns and issue cards. */
    BoardDto getBoard(Long projectId);

    /**
     * Moves a card to {@code request.columnId()} at {@code request.position()},
     * updating the issue status and enforcing optimistic locking via {@code request.version()}.
     */
    BoardCardDto moveCard(Long issueId, MoveCardRequest request);
}
