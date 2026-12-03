package com.devtrack.common.exception;

import com.devtrack.common.response.ApiResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        response = new MockHttpServletResponse();
    }

    private MockHttpServletRequest apiRequest(String path) {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRequestURI(path);
        return req;
    }

    private MockHttpServletRequest pageRequest(String path) {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setContextPath("/devtrack");
        req.setRequestURI("/devtrack" + path);
        return req;
    }

    @Test
    void badRequest_handlesApiAndPageRequests() {
        Object apiRes = handler.handleBadRequest(new BadRequestException("Bad"), apiRequest("/api/tasks"), response);
        assertInstanceOf(ResponseEntity.class, apiRes);
        ResponseEntity<?> entity = (ResponseEntity<?>) apiRes;
        assertEquals(HttpStatus.BAD_REQUEST, entity.getStatusCode());
        assertEquals("BAD_REQUEST", ((ApiResult<?>) entity.getBody()).getError().getCode());

        Object pageRes = handler.handleBadRequest(new IllegalArgumentException("Bad"), pageRequest("/tasks"), response);
        assertInstanceOf(ModelAndView.class, pageRes);
        assertEquals("error/404", ((ModelAndView) pageRes).getViewName());
    }

    @Test
    void validation_handlesFieldErrorAndFallback() throws Exception {
        Method method = GlobalExceptionHandlerTest.class.getDeclaredMethod("dummyMethod", String.class);
        MethodParameter param = new MethodParameter(method, 0);

        BeanPropertyBindingResult bindingWithField = new BeanPropertyBindingResult(new Object(), "obj");
        bindingWithField.addError(new FieldError("obj", "title", "Title is required"));
        MethodArgumentNotValidException exWithField = new MethodArgumentNotValidException(param, bindingWithField);

        ResponseEntity<?> apiRes = (ResponseEntity<?>) handler.handleValidation(exWithField, apiRequest("/api/tasks"), response);
        assertEquals(HttpStatus.BAD_REQUEST, apiRes.getStatusCode());
        assertEquals("Title is required", ((ApiResult<?>) apiRes.getBody()).getError().getMessage());

        BeanPropertyBindingResult emptyBinding = new BeanPropertyBindingResult(new Object(), "obj");
        MethodArgumentNotValidException exEmpty = new MethodArgumentNotValidException(param, emptyBinding);
        ModelAndView pageRes = (ModelAndView) handler.handleValidation(exEmpty, pageRequest("/tasks"), response);
        assertEquals("error/404", pageRes.getViewName());
    }

    @SuppressWarnings("unused")
    private void dummyMethod(String input) {}

    @Test
    void unauthorized_handlesApiAndPageRequests() {
        ResponseEntity<?> apiRes = (ResponseEntity<?>) handler.handleUnauthorized(
                new UnauthorizedException("Login required"), apiRequest("/api/me"));
        assertEquals(HttpStatus.UNAUTHORIZED, apiRes.getStatusCode());

        ModelAndView pageRes = (ModelAndView) handler.handleUnauthorized(
                new UnauthorizedException("Expired"), pageRequest("/dashboard"));
        assertEquals("redirect:/login?expired", pageRes.getViewName());
    }

    @Test
    void forbidden_handlesApiAndPageRequests() {
        ResponseEntity<?> apiRes = (ResponseEntity<?>) handler.handleForbidden(
                new ForbiddenException("Denied"), apiRequest("/api/admin"), response);
        assertEquals(HttpStatus.FORBIDDEN, apiRes.getStatusCode());

        ModelAndView pageRes = (ModelAndView) handler.handleForbidden(
                new ForbiddenException("Denied"), pageRequest("/admin"), response);
        assertEquals("error/403", pageRes.getViewName());
    }

    @Test
    void notFound_handlesApiAndPageRequests() {
        ResponseEntity<?> apiRes = (ResponseEntity<?>) handler.handleNotFound(
                new ResourceNotFoundException("Missing"), apiRequest("/api/projects/99"), response);
        assertEquals(HttpStatus.NOT_FOUND, apiRes.getStatusCode());

        ModelAndView pageRes = (ModelAndView) handler.handleNotFound(
                new NoResourceFoundException(HttpMethod.GET, "/missing", "/missing"), pageRequest("/missing"), response);
        assertEquals("error/404", pageRes.getViewName());
    }

    @Test
    void conflict_handlesApiAndPageRequests() {
        ResponseEntity<?> apiRes = (ResponseEntity<?>) handler.handleConflict(
                new ConflictException("Duplicate"), apiRequest("/api/users"), response);
        assertEquals(HttpStatus.CONFLICT, apiRes.getStatusCode());

        ModelAndView pageRes = (ModelAndView) handler.handleConflict(
                new ConflictException("Duplicate"), pageRequest("/users"), response);
        assertEquals("error/500", pageRes.getViewName());
    }

    @Test
    void genericException_handlesApiAndPageRequests() {
        ResponseEntity<?> apiRes = (ResponseEntity<?>) handler.handleGeneric(
                new RuntimeException("Boom"), apiRequest("/api/boom"), response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, apiRes.getStatusCode());

        ModelAndView pageRes = (ModelAndView) handler.handleGeneric(
                new RuntimeException("Boom"), pageRequest("/boom"), response);
        assertEquals("error/500", pageRes.getViewName());
    }
}