package ru.university.court.server.controller;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.court.server.entity.User;
import ru.university.court.server.repository.UserRepository;
import ru.university.court.server.security.JwtUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * REST-контроллер аутентификации.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null || !user.isEnabled()
                || !BCrypt.checkpw(password, user.getPasswordHash())) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Неверный логин или пароль"));
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(),
                user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", user.getRole().name());
        response.put("fullName", user.getFullName());
        return ResponseEntity.ok(response);
    }
}