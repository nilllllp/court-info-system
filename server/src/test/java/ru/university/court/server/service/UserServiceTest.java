package ru.university.court.server.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.university.court.server.entity.User;
import ru.university.court.server.entity.enums.Role;
import ru.university.court.server.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Тесты {@link UserService}.
 * <p>
 * Используют Mockito — репозиторий заменён заглушкой {@link Mock},
 * сервис — {@link InjectMocks}. Не требуют Spring-контекста.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    /**
     * Смена роли обновляет поле {@code role}.
     */
    @Test
    void changeRole_updatesRole() {
        User u = new User();
        u.setId(1L);
        u.setRole(Role.CITIZEN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(userRepository.save(any())).thenReturn(u);

        User result = userService.changeRole(1L, "JUDGE");
        assertEquals(Role.JUDGE, result.getRole());
    }

    /**
     * Создание пользователя хэширует пароль BCrypt.
     */
    @Test
    void create_hashesPassword() {
        User u = new User();
        u.setUsername("newuser");
        u.setPasswordHash("secret");
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.create(u);
        assertNotEquals("secret", saved.getPasswordHash());
        assertTrue(saved.getPasswordHash().startsWith("$2a$"));
    }

    /**
     * Блокировка меняет флаг {@code enabled}.
     */
    @Test
    void setEnabled_togglesFlag() {
        User u = new User();
        u.setId(1L);
        u.setEnabled(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(userRepository.save(any())).thenReturn(u);

        User result = userService.setEnabled(1L, false);
        assertFalse(result.isEnabled());
    }
}