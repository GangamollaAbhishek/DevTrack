package com.devtrack.backlog.api;

import com.devtrack.issue.api.IssueDto;
import com.devtrack.issue.api.IssueStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for DTOs in {@code com.devtrack.backlog.api}.
 */
class BacklogApiDtoTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void backlogItemDto_ShouldExposeExpectedFields() {
        IssueDto issue = new IssueDto(100L, "DT-1", 10L, "Login bug", "Bug", "High",
                IssueStatus.TODO, 2L, 1L, 3, null);
        BacklogItemDto backlogItem = new BacklogItemDto(7L, 10L, 100L, 0, issue);

        assertThat(backlogItem.id()).isEqualTo(7L);
        assertThat(backlogItem.projectId()).isEqualTo(10L);
        assertThat(backlogItem.issueId()).isEqualTo(100L);
        assertThat(backlogItem.position()).isZero();
        assertThat(backlogItem.issue()).isEqualTo(issue);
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
