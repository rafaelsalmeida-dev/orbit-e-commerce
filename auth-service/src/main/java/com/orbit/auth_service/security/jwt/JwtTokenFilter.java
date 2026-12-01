package com.orbit.auth_service.security.jwt;

import com.orbit.auth_service.exception.ExceptionResponse;
import com.orbit.auth_service.exception.InvalidJwtAuthenticationException;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Date;


public class JwtTokenFilter extends OncePerRequestFilter {


    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    public JwtTokenFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/v1/auth/login")
                || path.startsWith("/api/v1/auth/refresh");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            var token = jwtTokenProvider.resolveToken(request);

            if(StringUtils.isNotBlank(token) && jwtTokenProvider.validateAccessToken(token)) {

                Authentication authentication = jwtTokenProvider.authentication(token);

                if(authentication != null) {

                    SecurityContextHolder.getContext().setAuthentication(authentication);

                }

            }
            filterChain.doFilter(request, response);
        } catch (InvalidJwtAuthenticationException ex) {
            SecurityContextHolder.clearContext();

            ExceptionResponse body = new ExceptionResponse(
                    new Date(),
                    ex.getMessage(),
                    "uri=" + request.getRequestURI()
            );

            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getWriter(), body);
        }

    }
}
