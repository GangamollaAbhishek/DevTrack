package com.devtrack.board.service;

import com.devtrack.board.api.BoardCardDto;
import com.devtrack.board.api.BoardColumnDto;
import com.devtrack.board.api.BoardDto;
import com.devtrack.board.api.BoardService;
import com.devtrack.board.api.MoveCardRequest;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sample-data implementation of {@link BoardService}.
 */
@Service
@Profile("!mock")
public class BoardServiceImpl implements BoardService {

    private final Map<Long, BoardCardDto> cards = new ConcurrentHashMap<>();

    public BoardServiceImpl() {
        cards.put(1L, new BoardCardDto(1L, "DT-1", "Set up Flyway migrations", "High", 2L, 3, 1L, 0, 1L));
        cards.put(2L, new BoardCardDto(2L, "DT-2", "Build Kanban drag and drop", "Critical", 3L, 5, 2L, 0, 1L));
        cards.put(3L, new BoardCardDto(3L, "DT-3", "Review board API contract", "Medium", 2L, 2, 3L, 0, 1L));
        cards.put(4L, new BoardCardDto(4L, "DT-4", "Create shared UI layout", "Low", 4L, 2, 4L, 0, 1L));
    }

    @Override
    public BoardDto getBoard(Long projectId) {
        List<BoardColumnDto> columns = List.of(
                buildColumn(1L, 1L, "TO DO", 1, null),
                buildColumn(2L, 2L, "IN PROGRESS", 2, 5),
                buildColumn(3L, 3L, "IN REVIEW", 3, 3),
                buildColumn(4L, 4L, "DONE", 4, null)
        );
        return new BoardDto(1L, projectId, "DevTrack Kanban Board", columns);
    }

    @Override
    public BoardCardDto moveCard(Long issueId, MoveCardRequest request) {
        BoardCardDto existing = cards.get(issueId);
        if (existing == null) {
            throw new ResourceNotFoundException("Board card not found for issue: " + issueId);
        }
        if (!existing.version().equals(request.version())) {
            throw new ConflictException("This card was changed by someone else. Refresh the board.");
        }
        BoardCardDto moved = new BoardCardDto(
                existing.issueId(),
                existing.issueKey(),
                existing.title(),
                existing.priority(),
                existing.assigneeId(),
                existing.storyPoints(),
                request.columnId(),
                request.position(),
                existing.version() + 1
        );
        cards.put(issueId, moved);
        return moved;
    }

    private BoardColumnDto buildColumn(Long columnId, Long statusId, String name, int sortOrder, Integer wipLimit) {
        List<BoardCardDto> columnCards = cards.values().stream()
                .filter(card -> card.columnId().equals(columnId))
                .sorted(Comparator.comparingInt(BoardCardDto::position))
                .toList();
        return new BoardColumnDto(columnId, statusId, name, sortOrder, wipLimit, columnCards);
    }
}