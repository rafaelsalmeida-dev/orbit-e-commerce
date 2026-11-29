package com.orbit.auth_service.config;

import com.orbit.auth_service.security.jwt.JwtTokenFilter;
import com.orbit.auth_service.security.jwt.JwtTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import java.util.HashMap;
import java.util.Map;

@EnableWebSecurity
@Configuration
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;

    public SecurityConfig(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        JwtTokenFilter customFilter = new JwtTokenFilter(jwtTokenProvider);

        return http.
                httpBasic(AbstractHttpConfigurer::disable)
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                )
                                .addFilterBefore(customFilter, UsernamePasswordAuthenticationFilter.class)
                                        .sessionManagement(
                                                session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                                        )

                .authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests.requestMatchers(
                        "/auth/login",
                        "/auth/signUp",
                        "/auth/refresh/**",
                        "/swagger-ui/**",
                        "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated()
                )
                .cors(cors -> {})
                .build();

    }

    @Bean
    PasswordEncoder passwordEncoder() {

        PasswordEncoder pbkdf2Encoder = new Pbkdf2PasswordEncoder(
                "",
                16,
                600000,
                Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256
        );

        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("pbkdf2", pbkdf2Encoder);
        DelegatingPasswordEncoder passwordEncoder = new DelegatingPasswordEncoder("pbkdf2", encoders);

       passwordEncoder.setDefaultPasswordEncoderForMatches(pbkdf2Encoder);

       return passwordEncoder;

    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();

    }
}
