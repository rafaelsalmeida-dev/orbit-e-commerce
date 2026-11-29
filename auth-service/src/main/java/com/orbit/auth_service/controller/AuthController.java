package com.orbit.auth_service.controller;

import com.orbit.auth_service.dto.AccountCredentialsDto;
import com.orbit.auth_service.dto.TokenDto;
import com.orbit.auth_service.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDto> login(@RequestBody AccountCredentialsDto accountCredentialsDto) {

        TokenDto response = authService.login(accountCredentialsDto);
        return ResponseEntity.ok(response);

    }
}
