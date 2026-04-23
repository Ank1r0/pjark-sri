package edu.pja.s22734.spring04secutiry.controller;


import edu.pja.s22734.spring04secutiry.dto.LoginRequestDto;
import edu.pja.s22734.spring04secutiry.dto.LoginResponseDto;
import edu.pja.s22734.spring04secutiry.security.JwtIssuer;
import edu.pja.s22734.spring04secutiry.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtIssuer jwtIssuer;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        //1 - authenticate user
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        loginRequestDto.getEmail(),
                        loginRequestDto.getPassword())
        );

        //2 - create and return JWT token based on user's data
        if (authentication.isAuthenticated()) {
            UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
            String token = jwtIssuer.issue(user);
            LoginResponseDto resp = LoginResponseDto.builder()
                    .token(token)
                    .build();
            return ResponseEntity.ok(resp);
        } else {
            ResponseEntity response = ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            return response;
        }
    }

}
