package com.devtrack.auth.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Role} and {@link Permission} entities.
 */
class RolePermissionTest {

    @Test
    void permissionOnCreate_ShouldSetCreatedAtOnlyWhenNull() {
        Permission permission = Permission.builder()
                .name("ISSUE_EDIT")
                .description("Edit issues")
                .build();

        permission.onCreate();
        Instant firstTimestamp = permission.getCreatedAt();
        assertThat(firstTimestamp).isNotNull();

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        permission.setCreatedAt(fixed);
        permission.onCreate();
        assertThat(permission.getCreatedAt()).isEqualTo(fixed);
    }

    @Test
    void roleOnCreate_ShouldSetCreatedAtOnlyWhenNullAndHoldPermissions() {
        Permission read = Permission.builder()
                .name("PROJECT_VIEW")
                .description("View projects")
                .build();
        read.onCreate();

        Role viewer = Role.builder()
                .name("VIEWER")
                .description("Read-only role")
                .build();
        viewer.onCreate();
        viewer.getPermissions().add(read);

        assertThat(viewer.getCreatedAt()).isNotNull();
        assertThat(viewer.getPermissions()).containsExactly(read);

        Instant fixed = Instant.parse("2026-01-01T00:00:00Z");
        viewer.setCreatedAt(fixed);
        viewer.onCreate();
        assertThat(viewer.getCreatedAt()).isEqualTo(fixed);
    }
}

