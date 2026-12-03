package com.devtrack.project.web;

import com.devtrack.project.api.ProjectDto;
import com.devtrack.project.api.ProjectStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectFormTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private static ProjectForm validForm() {
        ProjectForm form = new ProjectForm();
        form.setKey("DT");
        form.setName("DevTrack");
        form.setDescription("About");
        form.setOwnerId(2L);
        return form;
    }

    private Set<ConstraintViolation<ProjectForm>> check(ProjectForm form) {
        return validator.validate(form);
    }

    @Test
    void validForm_HasNoViolations() {
        assertThat(check(validForm())).isEmpty();
    }

    @Test
    void description_IsOptional() {
        ProjectForm form = validForm();
        form.setDescription(null);
        assertThat(check(form)).isEmpty();
    }

    @Test
    void key_MustBeTwoToTenUppercaseLetters() {
        for (String bad : new String[] {"dt", "D", "ABCDEFGHIJK", "D1", "D-T"}) {
            ProjectForm form = validForm();
            form.setKey(bad);
            assertThat(check(form)).as("key %s", bad)
                    .extracting(v -> v.getPropertyPath().toString()).containsExactly("key");
        }
        for (String good : new String[] {"DT", "ABCDEFGHIJ"}) {
            ProjectForm form = validForm();
            form.setKey(good);
            assertThat(check(form)).as("key %s", good).isEmpty();
        }
    }

    @Test
    void key_IsRequired() {
        ProjectForm form = validForm();
        form.setKey(null);
        assertThat(check(form)).extracting(ConstraintViolation::getMessage)
                .containsExactly("Key is required");
    }

    @Test
    void name_MustBeThreeToHundredCharacters() {
        ProjectForm tooShort = validForm();
        tooShort.setName("ab");
        ProjectForm tooLong = validForm();
        tooLong.setName("x".repeat(101));
        ProjectForm limit = validForm();
        limit.setName("x".repeat(100));

        assertThat(check(tooShort)).extracting(v -> v.getPropertyPath().toString()).containsExactly("name");
        assertThat(check(tooLong)).extracting(v -> v.getPropertyPath().toString()).containsExactly("name");
        assertThat(check(limit)).isEmpty();
    }

    @Test
    void name_IsRequired() {
        ProjectForm form = validForm();
        form.setName(null);
        assertThat(check(form)).extracting(ConstraintViolation::getMessage)
                .containsExactly("Name is required");
    }

    @Test
    void description_IsLimitedToThousandCharacters() {
        ProjectForm tooLong = validForm();
        tooLong.setDescription("x".repeat(1001));
        ProjectForm limit = validForm();
        limit.setDescription("x".repeat(1000));

        assertThat(check(tooLong)).extracting(v -> v.getPropertyPath().toString())
                .containsExactly("description");
        assertThat(check(limit)).isEmpty();
    }

    @Test
    void owner_IsRequired() {
        ProjectForm form = validForm();
        form.setOwnerId(null);
        assertThat(check(form)).extracting(ConstraintViolation::getMessage)
                .containsExactly("Owner is required");
    }

    @Test
    void from_CopiesTheProjectIntoTheForm() {
        ProjectForm form = ProjectForm.from(
                new ProjectDto(1L, "DT", "DevTrack", "About", 2L, ProjectStatus.ACTIVE));

        assertThat(form.getKey()).isEqualTo("DT");
        assertThat(form.getName()).isEqualTo("DevTrack");
        assertThat(form.getDescription()).isEqualTo("About");
        assertThat(form.getOwnerId()).isEqualTo(2L);
    }
}
