package com.orbit.auth_service.service;

import com.orbit.auth_service.dto.AccountCredentialsDto;
import com.orbit.auth_service.dto.AccountResponseDto;
import com.orbit.auth_service.dto.TokenDto;
import com.orbit.auth_service.exception.EmailAlreadyRegisteredException;
import com.orbit.auth_service.repository.UserRepository;
import com.orbit.auth_service.security.jwt.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.parameters.P;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public TokenDto login(AccountCredentialsDto credentials) {

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                credentials.getEmail(),
                credentials.getPassword()
        ));

        String email = authentication.getName();

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();


        return jwtTokenProvider.createAccessToken(email, roles);


    }

    public TokenDto refresh(String email, String refreshToken) {

        var user = userRepository.existsByEmail(email);
        if(!user) throw new UsernameNotFoundException("Email not found");
        return jwtTokenProvider.refreshToken(refreshToken);

    }



}
