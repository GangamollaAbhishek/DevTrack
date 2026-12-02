package com.devtrack.user.api;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for DTOs in {@code com.devtrack.user.api}.
 */
class UserApiDtoTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void authResponseDto_TwoArgConstructor_ShouldDefaultToBearerTokenType() {
        UserDto user = new UserDto(1L, "Asha Rao", "asha@devtrack.test", UserDto.ADMIN, true);

        AuthResponseDto response = new AuthResponseDto("jwt-token", user);

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.user()).isEqualTo(user);
    }

    @Test
    void loginAndRegisterDtos_ShouldValidateRequiredFields() {
        LoginRequestDto validLogin = new LoginRequestDto("asha@devtrack.test", "secret123");
        LoginRequestDto invalidLogin = new LoginRequestDto("not-an-email", "");

        RegisterRequestDto validRegister = new RegisterRequestDto("Asha Rao", "asha@devtrack.test", "secret123");
        RegisterRequestDto invalidRegister = new RegisterRequestDto("", "bad", "short");

        assertThat(validator.validate(validLogin)).isEmpty();
        assertThat(validator.validate(invalidLogin)).hasSize(2);
        assertThat(validator.validate(validRegister)).isEmpty();
        assertThat(validator.validate(invalidRegister)).hasSize(3);
    }
}

