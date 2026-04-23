package edu.pja.s22734.spring04secutiry.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtIssuer {

    private final JwtProperties jwtProperties;

    public String issue(UserPrincipal userPrincipal) {
        String secretKey = jwtProperties.getSecretKey();
        List<String> roles = userPrincipal.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        String token = JWT.create()
                .withSubject(String.valueOf(userPrincipal.getUserId()))
                .withExpiresAt(Instant.now().plus(Duration.ofMinutes(999)))
                .withClaim("email", userPrincipal.getEmail())
                .withClaim("first_name", userPrincipal.getFirstName())
                .withClaim("second_name", userPrincipal.getLastName())
                .withClaim("roles", roles)
                .sign(Algorithm.HMAC256(secretKey));
        return token;
    }
}
