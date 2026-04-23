package edu.pja.s22734.spring04secutiry.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder jwtDecoder;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            extractTokenFromRequest(request) //extract token string from http request
                    .map(jwtDecoder::decode) //create UserPrincipal object based on token data
                    .map(UserPrincipalAuthenticationToken::new) //create Spring authorization token (include data from the JWT token)
                    .ifPresent(principalAuthenticationToken -> { //if previous steps are successful, authorize user in Spring Security Context
                        SecurityContextHolder.getContext().setAuthentication(principalAuthenticationToken);
                    });
        } catch (Exception e) {
            log.error("JWT authentication failed: {}", e.getMessage());
        }
        filterChain.doFilter(request, response); //continue request processing
    }


    private Optional<String> extractTokenFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        String tokenPrefix = "Bearer ";
        if (token != null && token.startsWith(tokenPrefix)) {
            return Optional.of(token.substring(tokenPrefix.length()));
        } else {
            return Optional.empty();
        }
    }
}
