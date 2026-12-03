package com.devtrack.sprint.stub;

import com.devtrack.common.exception.BadRequestException;
import com.devtrack.common.exception.ConflictException;
import com.devtrack.common.exception.ResourceNotFoundException;
import com.devtrack.sprint.api.SprintDto;
import com.devtrack.sprint.api.SprintFormDto;
import com.devtrack.sprint.api.SprintStatus;
import com.devtrack.sprint.api.SprintSummaryDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Tests for {@link StubSprintService}. */
class StubSprintServiceTest {

    private StubSprintService service;

    @BeforeEach
    void setUp() {
        service = new StubSprintService();
    }

    private static SprintFormDto form(String name) {
        return new SprintFormDto(name, "Goal", LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 27));
    }

    @Test
    void findByProject_ShouldReturnSeedSprintsOfThatProjectOnly() {
        assertThat(service.findByProject(1L)).hasSize(3);
        assertThat(service.findByProject(99L)).isEmpty();
    }

    @Test
    void findById_ShouldFindExistingAndReturnEmptyForUnknown() {
        assertThat(service.findById(2L)).isPresent();
        assertThat(service.findById(99L)).isEmpty();
    }

    @Test
    void findActiveByProject_ShouldReturnTheActiveSprint() {
        assertThat(service.findActiveByProject(1L)).get()
                .extracting(SprintDto::status).isEqualTo(SprintStatus.ACTIVE);
        assertThat(service.findActiveByProject(99L)).isEmpty();
    }

    @Test
    void create_ShouldAddPlannedSprintWithNextId() {
        SprintDto created = service.create(1L, form("  Sprint 4  "));

        assertThat(created.id()).isEqualTo(4L);
        assertThat(created.name()).isEqualTo("Sprint 4");
        assertThat(created.status()).isEqualTo(SprintStatus.PLANNED);
        assertThat(service.findByProject(1L)).hasSize(4);
    }

    @Test
    void create_WithTakenName_ShouldThrowConflict() {
        assertThatThrownBy(() -> service.create(1L, form("sprint 1")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void update_ShouldChangeNameAndKeepStatus() {
        SprintDto updated = service.update(3L, form("Sprint 3 renamed"));

        assertThat(updated.name()).isEqualTo("Sprint 3 renamed");
        assertThat(updated.status()).isEqualTo(SprintStatus.PLANNED);
    }

    @Test
    void update_OnCompletedSprint_ShouldThrowConflict() {
        assertThatThrownBy(() -> service.update(1L, form("New name")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void start_WhenAnotherSprintIsActive_ShouldThrowConflict() {
        assertThatThrownBy(() -> service.start(3L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void start_OnSprintThatIsNotPlanned_ShouldThrowBadRequest() {
        assertThatThrownBy(() -> service.start(2L)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void complete_ThenStart_ShouldMoveTheSprintsAlong() {
        assertThat(service.complete(2L).status()).isEqualTo(SprintStatus.COMPLETED);
        assertThat(service.start(3L).status()).isEqualTo(SprintStatus.ACTIVE);
    }

    @Test
    void complete_OnSprintThatIsNotActive_ShouldThrowBadRequest() {
        assertThatThrownBy(() -> service.complete(3L)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void summary_ShouldReturnZeroCountsAndRejectUnknownSprint() {
        assertThat(service.summary(2L)).isEqualTo(new SprintSummaryDto(2L, 0, 0, 0, 0));
        assertThatThrownBy(() -> service.summary(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void service_ShouldBeActiveOnlyInMockProfile() {
        assertThat(StubSprintService.class.getAnnotation(Profile.class).value()).containsExactly("mock");
    }
}
