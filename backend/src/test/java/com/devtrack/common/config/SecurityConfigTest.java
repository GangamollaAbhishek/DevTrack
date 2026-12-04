
package com.devtrack.common.config;

import com.devtrack.common.controller.HomeController;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = HomeController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Login page tests

    @Test
    void loginPageShouldReturnLoginView() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    void registerPageShouldReturnRegisterView() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    // CSRF protection tests

    @Test
    void loginWithoutCsrfTokenShouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/login"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerWithoutCsrfTokenShouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/register"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void logoutShouldRequireCsrfToken() throws Exception {

        mockMvc.perform(post("/logout"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    // Authorization test

    @Test
    void anonymousUserAccessingProtectedUrlShouldRedirectToLogin()
            throws Exception {

        mockMvc.perform(get("/projects"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // Password encoder test

    @Test
    void passwordEncoderShouldUseBCrypt() {

        assertThat(passwordEncoder)
                .isInstanceOf(BCryptPasswordEncoder.class);

        String encoded = passwordEncoder.encode("secret123");

        assertThat(passwordEncoder.matches("secret123", encoded))
                .isTrue();

        assertThat(passwordEncoder.matches("wrong", encoded))
                .isFalse();
    }
}
