package com.devtrack.project.stub;

import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StubProjectServiceTest {

    private final StubProjectService service = new StubProjectService();

    @Test
    void returnsThreeProjectsWithUniqueKeys() {
        assertThat(service.findAll()).hasSize(3);
        assertThat(service.findAll()).extracting(ProjectDto::key)
                .containsExactly("DT", "WEB", "OPS");
    }

    @Test
    void exactlyOneProjectIsArchived() {
        assertThat(service.findAll()).filteredOn(ProjectDto::isArchived)
                .extracting(ProjectDto::key).containsExactly("OPS");
        assertThat(service.findById(3L)).get()
                .extracting(ProjectDto::status).isEqualTo(ProjectStatus.ARCHIVED);
    }

    @Test
    void findByKeyIgnoresCase() {
        assertThat(service.findByKey("web")).get().extracting(ProjectDto::id).isEqualTo(2L);
        assertThat(service.findByKey("XX")).isEmpty();
    }
}
