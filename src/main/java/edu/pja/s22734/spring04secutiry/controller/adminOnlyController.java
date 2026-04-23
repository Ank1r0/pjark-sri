package edu.pja.s22734.spring04secutiry.controller;


import edu.pja.s22734.spring04secutiry.dto.CreateUserDto;
import edu.pja.s22734.spring04secutiry.entity.UserEntity;
import edu.pja.s22734.spring04secutiry.repos.userRepo;
import edu.pja.s22734.spring04secutiry.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/admin_only")
@RequiredArgsConstructor
public class adminOnlyController {

    @GetMapping
    public String ping()
    {
        return "Administration service is working.";
    }

    @GetMapping("/check_credentials")
    public String securedHello(@AuthenticationPrincipal UserPrincipal userPrincipal)
    {

        return String.format("current admin: %s %s!",
                userPrincipal.getFirstName(),userPrincipal.getLastName());
    }

    private final userRepo userRepository;
    private final PasswordEncoder passwordEncoder;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create_user")
    public ResponseEntity<UserEntity> createUser(@RequestBody CreateUserDto dto) {
        UserEntity user = UserEntity.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(dto.getRole())
                .build();
        UserEntity saved = userRepository.save(user);
        return ResponseEntity.ok(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete_user/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable     Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/edit_user/{id}")
    public ResponseEntity<UserEntity> editUser(@PathVariable Long id, @RequestBody CreateUserDto dto) {
        return userRepository.findById(id)
                .map(user -> {
                    if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
                    if (dto.getLastName() != null) user.setLastName(dto.getLastName());
                    if (dto.getEmail() != null) user.setEmail(dto.getEmail());
                    if (dto.getPassword() != null) user.setPassword(passwordEncoder.encode(dto.getPassword()));
                    if (dto.getRole() != null) user.setRole(dto.getRole());
                    return ResponseEntity.ok(userRepository.save(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/get_all_users")
    public ResponseEntity<List<UserEntity>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
}
