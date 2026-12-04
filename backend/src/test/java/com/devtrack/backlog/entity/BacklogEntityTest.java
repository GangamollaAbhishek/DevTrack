package com.devtrack.backlog.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BacklogEntityTest {

    @Test
    void backlogItem_ShouldInitializeFieldsAndTimestamp() {
        BacklogItem item = BacklogItem.builder()
                .id(5L)
                .projectId(10L)
                .issueId(100L)
                .position(0)
                .build();
        item.onTouch();

        assertThat(item.getId()).isEqualTo(5L);
        assertThat(item.getProjectId()).isEqualTo(10L);
        assertThat(item.getIssueId()).isEqualTo(100L);
        assertThat(item.getPosition()).isZero();
        assertThat(item.getUpdatedAt()).isNotNull();
    }
}
