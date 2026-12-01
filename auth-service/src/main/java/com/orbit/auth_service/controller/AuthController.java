package com.orbit.auth_service.controller;

import com.orbit.auth_service.dto.AccountCredentialsDto;
import com.orbit.auth_service.dto.TokenDto;
import com.orbit.auth_service.service.AuthService;
import io.micrometer.common.util.StringUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDto> login(@Valid @RequestBody AccountCredentialsDto accountCredentialsDto) {

        TokenDto response = authService.login(accountCredentialsDto);
        return ResponseEntity.ok(response);

    }

    @PutMapping("/refresh/{email}")
    public ResponseEntity<?> refresh(@PathVariable("email") String email, @RequestHeader("Authorization") String refreshToken) {

        if (parametersAreInvalid(email, refreshToken)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid client request!");
        TokenDto token = authService.refresh(email, refreshToken);
        if(token == null ) return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid client request!");
        return ResponseEntity.ok(token);

    }

    private static boolean parametersAreInvalid(String email, String refreshToken) {
        return StringUtils.isBlank(email) || StringUtils.isBlank(refreshToken);
    }
}
