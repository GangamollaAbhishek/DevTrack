package com.devtrack.backlog.service;

import com.devtrack.backlog.api.BacklogItemDto;
import com.devtrack.backlog.api.BacklogOrderRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BacklogServiceImplTest {

    @Test
    void backlogService_ShouldListReorderAndMoveIssues() {
        BacklogServiceImpl service = new BacklogServiceImpl();

        assertThat(service.list(1L)).hasSize(3);

        service.reorder(new BacklogOrderRequest(1L, List.of(103L, 101L, 102L, 999L)));
        service.reorder(new BacklogOrderRequest(99L, List.of(101L)));
        assertThat(service.list(1L))
                .extracting(BacklogItemDto::issueId)
                .containsExactly(103L, 101L, 102L);

        service.addToSprint(2L, 101L);
        assertThat(service.list(1L)).hasSize(2);

        service.removeFromSprint(2L, 101L);
        assertThat(service.list(1L)).hasSize(3);

        service.removeFromSprint(2L, 102L);
        assertThat(service.list(1L)).hasSize(3);
    }
}
