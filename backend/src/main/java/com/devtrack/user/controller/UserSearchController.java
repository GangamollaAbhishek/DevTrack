package com.devtrack.user.controller;

import com.devtrack.common.response.ApiResult;
import com.devtrack.user.api.UserDto;
import com.devtrack.user.api.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for user lookup and AJAX user-picker autocomplete.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserSearchController {

    private final UserService userService;

    @GetMapping("/search")
    public ResponseEntity<ApiResult<List<UserDto>>> searchUsers(
            @RequestParam(name = "q", required = false, defaultValue = "") String query) {
        return ResponseEntity.ok(ApiResult.ok(userService.search(query)));
    }
}

