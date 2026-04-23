package edu.pja.s22734.spring04secutiry.controller;


import edu.pja.s22734.spring04secutiry.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/hello")
public class HelloController {

    @GetMapping
    public String hello()
    {
        return "Hello guest";
    }

    @GetMapping("/secured")
    public String securedHello(@AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        String msg = String.format("Hello %s %s! Your email is %s, your role is: %s",
                userPrincipal.getFirstName(),userPrincipal.getLastName(),userPrincipal.getEmail(),userPrincipal.getAuthorities());
        return msg;
    }
}
