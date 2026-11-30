package com.devtrack.common.exception;

import com.devtrack.common.response.ApiResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty()) {
            uri = uri.substring(contextPath.length());
        }
        return uri.startsWith("/api/");
    }

    @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class})
    public Object handleBadRequest(Exception ex, HttpServletRequest req, HttpServletResponse res) {
        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResult.fail("BAD_REQUEST", ex.getMessage()));
        }
        res.setStatus(HttpStatus.BAD_REQUEST.value());
        return new ModelAndView("error/404");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req, HttpServletResponse res) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Validation failed");
        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResult.fail("VALIDATION_ERROR", message));
        }
        res.setStatus(HttpStatus.BAD_REQUEST.value());
        return new ModelAndView("error/404");
    }

    @ExceptionHandler(UnauthorizedException.class)
    public Object handleUnauthorized(UnauthorizedException ex, HttpServletRequest req) {
        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResult.fail("UNAUTHORIZED", ex.getMessage()));
        }
        return new ModelAndView("redirect:/login?expired");
    }

    @ExceptionHandler(ForbiddenException.class)
    public Object handleForbidden(ForbiddenException ex, HttpServletRequest req, HttpServletResponse res) {
        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResult.fail("FORBIDDEN", ex.getMessage()));
        }
        res.setStatus(HttpStatus.FORBIDDEN.value());
        return new ModelAndView("error/403");
    }

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public Object handleNotFound(Exception ex, HttpServletRequest req, HttpServletResponse res) {
        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResult.fail("NOT_FOUND", ex.getMessage()));
        }
        res.setStatus(HttpStatus.NOT_FOUND.value());
        return new ModelAndView("error/404");
    }

    @ExceptionHandler(ConflictException.class)
    public Object handleConflict(ConflictException ex, HttpServletRequest req, HttpServletResponse res) {
        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResult.fail("CONFLICT", ex.getMessage()));
        }
        res.setStatus(HttpStatus.CONFLICT.value());
        return new ModelAndView("error/500");
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneric(Exception ex, HttpServletRequest req, HttpServletResponse res) {
        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResult.fail("INTERNAL_ERROR", "An unexpected error occurred"));
        }
        res.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new ModelAndView("error/500");
    }
}