package com.devtrack.project.web;

import com.devtrack.project.api.ProjectDto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form object for the project create and edit page.
 *
 * <p>Rules come from the module documentation. Blank text is turned into
 * {@code null} by the controller's binder, so {@code @NotNull} reports
 * "required" and the other rules only report real format problems.
 */
public class ProjectForm {

    @NotNull(message = "Key is required")
    @Pattern(regexp = "[A-Z]{2,10}", message = "Key must be 2 to 10 uppercase letters (A to Z)")
    private String key;

    @NotNull(message = "Name is required")
    @Size(min = 3, max = 100, message = "Name must be 3 to 100 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @NotNull(message = "Owner is required")
    private Long ownerId;

    /** Builds a pre-filled form for the edit page. */
    public static ProjectForm from(ProjectDto project) {
        ProjectForm form = new ProjectForm();
        form.setKey(project.key());
        form.setName(project.name());
        form.setDescription(project.description());
        form.setOwnerId(project.ownerId());
        return form;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
