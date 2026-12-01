package com.devtrack.user.service;

import com.devtrack.auth.entity.Role;
import com.devtrack.user.api.UserDto;
import com.devtrack.user.entity.User;
import com.devtrack.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void findById_WhenNull_ShouldReturnEmptyWithoutQueryingRepository() {
        assertThat(userService.findById(null)).isEmpty();
        verifyNoInteractions(userRepository);
    }

    @Test
    void findById_WhenUserExists_ShouldMapRoleToDto() {
        Role adminRole = Role.builder().name(UserDto.ADMIN).build();
        User user = User.builder()
                .id(1L)
                .fullName("Asha Rao")
                .email("asha@devtrack.test")
                .passwordHash("hash")
                .active(true)
                .roles(Set.of(adminRole))
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<UserDto> result = userService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().role()).isEqualTo(UserDto.ADMIN);
        assertThat(result.get().fullName()).isEqualTo("Asha Rao");
    }

    @Test
    void findAll_WhenUserHasNoRoles_ShouldFallbackToViewerRole() {
        User user = User.builder()
                .id(2L)
                .fullName("Vikram Das")
                .email("vikram@devtrack.test")
                .passwordHash("hash")
                .active(true)
                .build();
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserDto> result = userService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).role()).isEqualTo(UserDto.VIEWER);
    }

    @Test
    void search_WhenQueryIsBlank_ShouldReturnOnlyActivePagedUsers() {
        User active = User.builder()
                .id(1L).fullName("Active User").email("a@devtrack.test")
                .passwordHash("h").active(true).build();
        User inactive = User.builder()
                .id(2L).fullName("Inactive User").email("i@devtrack.test")
                .passwordHash("h").active(false).build();
        when(userRepository.findAll(PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(active, inactive)));

        List<UserDto> result = userService.search("   ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).email()).isEqualTo("a@devtrack.test");
    }

    @Test
    void search_WhenQueryIsNull_ShouldReturnActivePagedUsers() {
        User active = User.builder()
                .id(1L).fullName("Active User").email("a@devtrack.test")
                .passwordHash("h").active(true).build();
        when(userRepository.findAll(PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(active)));

        assertThat(userService.search(null)).hasSize(1);
    }

    @Test
    void search_WhenQueryIsProvided_ShouldDelegateTrimmedQueryToRepository() {
        User match = User.builder()
                .id(3L).fullName("Sneha Iyer").email("sneha@devtrack.test")
                .passwordHash("h").active(true).build();
        when(userRepository
                .findTop10ByActiveTrueAndFullNameContainingIgnoreCaseOrActiveTrueAndEmailContainingIgnoreCase(
                        "sneha", "sneha"))
                .thenReturn(List.of(match));

        List<UserDto> result = userService.search(" sneha ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).fullName()).isEqualTo("Sneha Iyer");
    }
}

