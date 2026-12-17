package ru.university.court.server.controller;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.university.court.server.entity.User;
import ru.university.court.server.entity.enums.Role;
import ru.university.court.server.repository.UserRepository;
import ru.university.court.server.security.JwtUtil;
import ru.university.court.server.security.SecurityConfig;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Тесты {@link AuthController}.
 * <p>
 * Проверяют успешный вход (возврат JWT) и неуспешный (401).
 */
@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtUtil jwtUtil;

    /**
     * Успешный вход возвращает JWT, роль и ФИО.
     */
    @Test
    void login_returnsToken_whenValid() throws Exception {
        User u = new User();
        u.setUsername("admin");
        u.setPasswordHash(BCrypt.hashpw("admin", BCrypt.gensalt()));
        u.setEnabled(true);
        u.setRole(Role.ADMIN);
        u.setFullName("Администратор");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(u));
        when(jwtUtil.generateToken(any(), any(), any())).thenReturn("jwt-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    /**
     * Неверный пароль возвращает {@code 401}.
     */
    @Test
    void login_returnsUnauthorized_whenPasswordWrong() throws Exception {
        User u = new User();
        u.setUsername("admin");
        u.setPasswordHash(BCrypt.hashpw("admin", BCrypt.gensalt()));
        u.setEnabled(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(u));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }
}