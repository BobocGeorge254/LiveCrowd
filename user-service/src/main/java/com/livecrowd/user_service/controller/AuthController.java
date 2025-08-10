package com.livecrowd.user_service.controller;

import com.livecrowd.user_service.dto.login.LoginRequest;
import com.livecrowd.user_service.dto.login.LoginResponse;
import com.livecrowd.user_service.dto.login.RefreshRequest;
import com.livecrowd.user_service.dto.register.RegisterRequest;
import com.livecrowd.user_service.dto.UserResponse;
import com.livecrowd.user_service.service.AuthService;
import com.livecrowd.user_service.validation.ValidationOrder;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final Validator validator;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request, ValidationOrder.class);

        if (!violations.isEmpty()) {
            Map<String, String> errors = new HashMap<>();
            for (ConstraintViolation<RegisterRequest> violation : violations) {
                String field = violation.getPropertyPath().toString();
                errors.put(field, violation.getMessage());
            }
            return ResponseEntity.badRequest().body(errors);
        }

        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest request) {
        LoginResponse response = authService.refreshAccessToken(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
        SecurityContextHolder.clearContext();
    }

}
