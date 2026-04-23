package edu.pja.s22734.spring04secutiry.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtDecoder {

    private final JwtProperties jwtProperties;

    public UserPrincipal decode(String token) {
        String secret = jwtProperties.getSecretKey();
        DecodedJWT decodedJWT = JWT
                .require(Algorithm.HMAC256(secret))
                .build()
                .verify(token);

        UserPrincipal principal = UserPrincipal.builder()
                .userId(Long.valueOf(decodedJWT.getSubject()))
                .email(decodedJWT.getClaim("email").asString())
                .firstName(decodedJWT.getClaim("first_name").asString())
                .lastName(decodedJWT.getClaim("second_name").asString())
                .authorities(getAuthorities(decodedJWT))
                .build();

        return principal;
    }

    private List<SimpleGrantedAuthority> getAuthorities(DecodedJWT decodedJWT) {
        List<SimpleGrantedAuthority> roles = decodedJWT
                .getClaim("roles")
                .asList(String.class)
                .stream().map(SimpleGrantedAuthority::new)
                .toList();
        return roles;
    }
}
