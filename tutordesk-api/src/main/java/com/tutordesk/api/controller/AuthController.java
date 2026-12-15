package com.tutordesk.api.controller;

import com.tutordesk.api.config.JwtService;
import com.tutordesk.api.dto.AuthDtos.LoginRequest;
import com.tutordesk.api.dto.AuthDtos.LoginResponse;
import com.tutordesk.api.dto.AuthDtos.ResetPasswordRequest;
import com.tutordesk.api.dto.AuthDtos.UserMeResponse;
import com.tutordesk.api.entity.Branch;
import com.tutordesk.api.entity.User;
import com.tutordesk.api.repository.UserRepository;
import com.tutordesk.api.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        String identifier = req.identifier().trim();
        User user = userRepository.findByEmailOrPhone(identifier, identifier)
                .filter(User::isActive)
                .orElse(null);

        if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid credentials"));
        }

        UserMeResponse me = toUserMe(user);
        return ResponseEntity.ok(new LoginResponse(
                jwtService.generateToken(user),
                user.getRole().name(),
                user.isMustResetPassword(),
                me
        ));
    }

    @GetMapping("/me")
    public UserMeResponse me() {
        return toUserMe(currentUserService.requireUser());
    }

    @PatchMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        User user = currentUserService.requireUser();
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setMustResetPassword(false);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Password updated"));
    }

    private UserMeResponse toUserMe(User user) {
        Branch branch = currentUserService.resolveBranch(user).orElse(null);
        return new UserMeResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.isMustResetPassword(),
                branch != null ? branch.getId() : null,
                branch != null ? branch.getName() : null
        );
    }
}
