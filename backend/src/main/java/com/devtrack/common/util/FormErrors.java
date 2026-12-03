package com.devtrack.common.util;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns a {@link BindingResult} into a simple map (field name to first error
 * message) that a JSP can read as {@code ${fieldErrors['key']}}.
 * Shared by every form controller.
 */
public final class FormErrors {

    private FormErrors() {
    }

    public static Map<String, String> from(BindingResult result) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return errors;
    }
}
