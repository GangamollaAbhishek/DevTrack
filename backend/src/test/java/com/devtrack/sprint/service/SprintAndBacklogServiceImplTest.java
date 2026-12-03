package com.devtrack.sprint.service;

import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.sprint.api.BacklogItemDto;
import com.devtrack.sprint.api.BacklogOrderRequest;
import com.devtrack.sprint.api.SprintDto;
import com.devtrack.sprint.api.SprintFormDto;
import com.devtrack.sprint.api.SprintStatus;
import com.devtrack.sprint.api.SprintSummaryDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SprintAndBacklogServiceImplTest {

    @Test
    void sprintService_ShouldManageSampleSprints() {
        SprintServiceImpl service = new SprintServiceImpl();

        assertThat(service.findById(1L)).isPresent();
        assertThat(service.findById(999L)).isEmpty();
        assertThat(service.findByProject(1L)).hasSize(3);
        assertThat(service.findByProject(99L)).isEmpty();
        assertThat(service.findActiveByProject(1L))
                .isPresent()
                .get()
                .extracting(SprintDto::status)
                .isEqualTo(SprintStatus.ACTIVE);

        SprintFormDto form = new SprintFormDto(
                "Sprint 4", "Reporting polish", LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 10));
        SprintDto created = service.create(1L, form);
        assertThat(created.status()).isEqualTo(SprintStatus.PLANNED);

        SprintDto updated = service.update(created.id(), new SprintFormDto(
                "Sprint 4 Updated", "Updated goal", form.startDate(), form.endDate()));
        assertThat(updated.name()).isEqualTo("Sprint 4 Updated");

        assertThat(service.start(created.id()).status()).isEqualTo(SprintStatus.ACTIVE);
        assertThat(service.complete(created.id()).status()).isEqualTo(SprintStatus.COMPLETED);

        SprintSummaryDto summary = service.summary(1L);
        assertThat(summary.totalIssues()).isEqualTo(8);

        assertThatThrownBy(() -> service.summary(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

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
