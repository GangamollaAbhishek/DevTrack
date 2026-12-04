package com.devtrack.backlog.service;

import com.devtrack.backlog.api.BacklogItemDto;
import com.devtrack.backlog.api.BacklogOrderRequest;
import com.devtrack.backlog.api.BacklogService;
import com.devtrack.issue.api.IssueDto;
import com.devtrack.issue.api.IssueStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sample-data implementation of {@link BacklogService}.
 */
@Service
@Profile("!mock")
public class BacklogServiceImpl implements BacklogService {

    private final Map<Long, BacklogItemDto> items = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(3L);

    public BacklogServiceImpl() {
        items.put(101L, new BacklogItemDto(1L, 1L, 101L, 0,
                new IssueDto(101L, "DT-101", 1L, "Add sprint burndown chart", "Story", "High",
                        IssueStatus.TODO, 2L, 1L, 5, null)));
        items.put(102L, new BacklogItemDto(2L, 1L, 102L, 1,
                new IssueDto(102L, "DT-102", 1L, "Configure email retry on failure", "Task", "Medium",
                        IssueStatus.TODO, 3L, 1L, 3, null)));
        items.put(103L, new BacklogItemDto(3L, 1L, 103L, 2,
                new IssueDto(103L, "DT-103", 1L, "Fix pagination filter persistence", "Bug", "Low",
                        IssueStatus.TODO, null, 2L, 2, null)));
    }

    @Override
    public List<BacklogItemDto> list(Long projectId) {
        return items.values().stream()
                .filter(item -> item.projectId().equals(projectId))
                .sorted(Comparator.comparingInt(BacklogItemDto::position))
                .toList();
    }

    @Override
    public void reorder(BacklogOrderRequest request) {
        List<Long> orderedIds = request.issueIds();
        for (int index = 0; index < orderedIds.size(); index++) {
            Long issueId = orderedIds.get(index);
            BacklogItemDto existing = items.get(issueId);
            if (existing != null && existing.projectId().equals(request.projectId())) {
                items.put(issueId, new BacklogItemDto(
                        existing.id(), existing.projectId(), existing.issueId(), index, existing.issue()));
            }
        }
    }

    @Override
    public void addToSprint(Long sprintId, Long issueId) {
        items.remove(issueId);
    }

    @Override
    public void removeFromSprint(Long sprintId, Long issueId) {
        if (!items.containsKey(issueId)) {
            long id = idSequence.incrementAndGet();
            int nextPos = items.size();
            IssueDto issue = new IssueDto(issueId, "DT-" + issueId, 1L, "Returned issue " + issueId,
                    "Task", "Medium", IssueStatus.TODO, null, 1L, 2, null);
            items.put(issueId, new BacklogItemDto(id, 1L, issueId, nextPos, issue));
        }
    }
}
