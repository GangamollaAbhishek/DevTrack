package com.devtrack.common.util;

import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FormErrorsTest {

    @Test
    void from_KeepsTheFirstMessagePerFieldInOrder() {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "form");
        result.addError(new FieldError("form", "key", "first key message"));
        result.addError(new FieldError("form", "key", "second key message"));
        result.addError(new FieldError("form", "name", "name message"));

        Map<String, String> errors = FormErrors.from(result);

        assertThat(errors).containsExactly(
                Map.entry("key", "first key message"),
                Map.entry("name", "name message"));
    }

    @Test
    void from_IgnoresErrorsThatAreNotTiedToAField() {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "form");
        result.addError(new ObjectError("form", "global problem"));

        assertThat(FormErrors.from(result)).isEmpty();
    }

    @Test
    void from_ReturnsAnEmptyMapWhenThereAreNoErrors() {
        assertThat(FormErrors.from(new BeanPropertyBindingResult(new Object(), "form"))).isEmpty();
    }
}
