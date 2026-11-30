package com.devtrack.user.stub;

import com.devtrack.user.api.UserDto;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class StubUserServiceTest {

    private final StubUserService service = new StubUserService();

    @Test
    void returnsFourUsersOnePerRole() {
        List<UserDto> users = service.findAll();
        Set<String> roles = users.stream().map(UserDto::role).collect(Collectors.toSet());

        assertThat(users).hasSize(4);
        assertThat(roles).containsExactlyInAnyOrder(
                UserDto.ADMIN, UserDto.PROJECT_MANAGER, UserDto.DEVELOPER, UserDto.VIEWER);
    }

    @Test
    void findByIdWorksForKnownAndUnknownIds() {
        assertThat(service.findById(3L)).get().extracting(UserDto::fullName).isEqualTo("Sneha Iyer");
        assertThat(service.findById(99L)).isEmpty();
    }

    @Test
    void searchMatchesNameAndEmailIgnoringCase() {
        assertThat(service.search("RAVI")).extracting(UserDto::id).containsExactly(2L);
        assertThat(service.search("sneha@")).extracting(UserDto::id).containsExactly(3L);
        assertThat(service.search("nobody")).isEmpty();
    }

    @Test
    void blankSearchReturnsActiveUsersCappedAtTen() {
        assertThat(service.search("")).hasSize(4);
        assertThat(service.search(null)).hasSize(4);
    }
}
