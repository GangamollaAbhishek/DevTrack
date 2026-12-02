package com.devtrack.user.entity;

import com.devtrack.auth.entity.Role;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link User} entity lifecycle and associations.
 */
class IdentityEntityTest {

    @Test
    void userLifecycleAndAssociations_ShouldInitializeDefaultsAndTimestamps() {
        Role developer = Role.builder()
                .name("DEVELOPER")
                .description("Developer role")
                .createdAt(Instant.now())
                .build();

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

        Instant fixedCreated = Instant.parse("2026-01-01T00:00:00Z");
        Instant fixedUpdated = Instant.parse("2026-01-02T00:00:00Z");
        user.setCreatedAt(fixedCreated);
        user.setUpdatedAt(fixedUpdated);
        user.onCreate();

        assertThat(user.getCreatedAt()).isEqualTo(fixedCreated);
        assertThat(user.getUpdatedAt()).isEqualTo(fixedUpdated);

        user.onUpdate();
        assertThat(user.getUpdatedAt()).isAfter(fixedUpdated);
    }
}
