package com.devtrack.user.entity;

import com.devtrack.auth.entity.Permission;
import com.devtrack.auth.entity.Role;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link User}, {@link Role}, and {@link Permission} entities.
 */
class IdentityEntityTest {

    @Test
    void userLifecycleAndAssociations_ShouldInitializeDefaultsAndRoles() {
        Permission issueCreate = Permission.builder()
                .name("ISSUE_CREATE")
                .description("Create issues")
                .createdAt(Instant.now())
                .build();

        Role developer = Role.builder()
                .name("DEVELOPER")
                .description("Developer role")
                .createdAt(Instant.now())
                .build();
        developer.getPermissions().add(issueCreate);

        User user = User.builder()
                .fullName("Jane Doe")
                .email("jane.doe@devtrack.io")
                .passwordHash("hashed-secret")
                .build();
        user.onCreate();
        user.getRoles().add(developer);

        assertThat(user.isActive()).isTrue();
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
        assertThat(user.getRoles()).containsExactly(developer);
        assertThat(developer.getPermissions()).containsExactly(issueCreate);
    }
}

