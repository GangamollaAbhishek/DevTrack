package com.devtrack.sprint.entity;

import com.devtrack.sprint.api.SprintStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SprintEntityTest {

    @Test
    void sprintLifecycle_ShouldSetDefaultsAndTimestamps() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 14);

        Sprint sprint = Sprint.builder()
                .id(1L)
                .projectId(10L)
                .name("Sprint 1")
                .goal("Core setup")
                .startDate(start)
                .endDate(end)
                .build();
        sprint.onCreate();

        assertThat(sprint.getStatus()).isEqualTo(SprintStatus.PLANNED);
        assertThat(sprint.getCreatedAt()).isNotNull();
        assertThat(sprint.getUpdatedAt()).isNotNull();

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        sprint.setCreatedAt(fixed);
        sprint.setUpdatedAt(fixed);
        sprint.onCreate();
        assertThat(sprint.getCreatedAt()).isEqualTo(fixed);
        assertThat(sprint.getUpdatedAt()).isEqualTo(fixed);

        sprint.onUpdate();
        assertThat(sprint.getUpdatedAt()).isAfter(fixed);
    }

    @Test
    void sprintIssueAndBacklogItem_ShouldInitializeTimestampsAndKeys() {
        SprintIssueId key1 = new SprintIssueId(1L, 100L);
        SprintIssueId key2 = new SprintIssueId(1L, 100L);
        SprintIssue sprintIssue = SprintIssue.builder().id(key1).build();
        sprintIssue.onCreate();

        assertThat(key1).isEqualTo(key2).hasSameHashCodeAs(key2);
        assertThat(sprintIssue.getAddedAt()).isNotNull();

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        sprintIssue.setAddedAt(fixed);
        sprintIssue.onCreate();
        assertThat(sprintIssue.getAddedAt()).isEqualTo(fixed);

        BacklogItem item = BacklogItem.builder()
                .id(5L)
                .projectId(10L)
                .issueId(100L)
                .position(0)
                .build();
        item.onTouch();

        assertThat(item.getPosition()).isZero();
        assertThat(item.getUpdatedAt()).isNotNull();
    }
}
