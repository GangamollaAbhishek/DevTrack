package com.devtrack.sprint.api;

import com.devtrack.issue.api.IssueDto;
import com.devtrack.issue.api.IssueStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for DTOs and enums in {@code com.devtrack.sprint.api}.
 */
class SprintApiDtoTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void sprintDtos_ShouldExposeExpectedFields() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 14);

        SprintDto sprint = new SprintDto(1L, 10L, "Sprint 1", "Deliver auth", SprintStatus.ACTIVE, start, end);
        SprintSummaryDto summary = new SprintSummaryDto(1L, 8, 5, 21, 13);
        IssueDto issue = new IssueDto(100L, "DT-1", 10L, "Login bug", "Bug", "High",
                IssueStatus.TODO, 2L, 1L, 3, null);
        BacklogItemDto backlogItem = new BacklogItemDto(7L, 10L, 100L, 0, issue);

        assertThat(sprint.status()).isEqualTo(SprintStatus.ACTIVE);
        assertThat(sprint.startDate()).isEqualTo(start);
        assertThat(sprint.endDate()).isEqualTo(end);
        assertThat(summary.completedIssues()).isEqualTo(5);
        assertThat(summary.totalStoryPoints()).isEqualTo(21);
        assertThat(backlogItem.issue()).isEqualTo(issue);
        assertThat(SprintStatus.values()).containsExactly(
                SprintStatus.PLANNED, SprintStatus.ACTIVE, SprintStatus.COMPLETED);
    }

    @Test
    void sprintFormDto_ShouldValidateRequiredFieldsAndSizes() {
        SprintFormDto valid = new SprintFormDto(
                "Sprint 1",
                "Core milestone",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 14)
        );
        SprintFormDto invalid = new SprintFormDto("S1", "x".repeat(301), null, null);

        assertThat(validator.validate(valid)).isEmpty();
        assertThat(validator.validate(invalid)).hasSize(4);
    }

    @Test
    void backlogOrderRequest_ShouldValidateAndCopyIssueIds() {
        BacklogOrderRequest valid = new BacklogOrderRequest(10L, List.of(101L, 102L));
        BacklogOrderRequest nullList = new BacklogOrderRequest(null, null);

        assertThat(valid.issueIds()).containsExactly(101L, 102L);
        assertThat(nullList.issueIds()).isEmpty();
        assertThat(validator.validate(valid)).isEmpty();
        assertThat(validator.validate(nullList)).hasSize(2);
    }
}
