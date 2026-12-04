package com.devtrack.user.controller;

import com.devtrack.user.api.UserDto;
import com.devtrack.user.api.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MVC tests for {@link UserSearchController}.
 */
@WebMvcTest(UserSearchController.class)
class UserSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    @WithMockUser
    void searchUsers_WithQuery_ShouldReturnMatchingUsersInApiResult() throws Exception {
        UserDto asha = new UserDto(1L, "Asha Rao", "asha@devtrack.test", UserDto.ADMIN, true);
        when(userService.search("asha")).thenReturn(List.of(asha));

        mockMvc.perform(get("/api/v1/users/search").param("q", "asha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].fullName").value("Asha Rao"))
                .andExpect(jsonPath("$.data[0].email").value("asha@devtrack.test"))
                .andExpect(jsonPath("$.data[0].role").value("ADMIN"));

        verify(userService).search("asha");
    }

    @Test
    @WithMockUser
    void searchUsers_WithoutQuery_ShouldDefaultToEmptyString() throws Exception {
        when(userService.search("")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/users/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());

        verify(userService).search("");
    }
}

