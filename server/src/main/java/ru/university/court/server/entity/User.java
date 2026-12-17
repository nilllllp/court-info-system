package ru.university.court.server.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.university.court.server.entity.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;

/**
 * Учётная запись пользователя системы.
 * <p>
 * Пароль хранится в виде BCrypt-хэша в поле {@link #passwordHash};
 * открытый пароль нигде не сохраняется. Флаг {@link #enabled} позволяет
 * временно блокировать учётную запись без удаления.
 * <p>
 * Связана с:
 * <ul>
 *   <li>{@link Judge} — отношением 1:1 (если пользователь — судья);</li>
 *   <li>{@link CourtCase#getSecretary()} — N:1 (если пользователь — секретарь).</li>
 * </ul>
 *
 * @see Role
 * @see ru.university.court.server.service.UserService
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
public class User {

    /** Уникальный идентификатор. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Логин. Уникален в системе. */
    @Column(nullable = false, unique = true)
    private String username;

    /** BCrypt-хэш пароля. В открытом виде пароль не хранится. */
    @JsonIgnore
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /** Полное имя (ФИО). */
    @Column(name = "full_name", nullable = false)
    private String fullName;

    /** Электронная почта. */
    private String email;

    /** Телефон. */
    private String phone;

    /** Роль пользователя. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.CITIZEN;

    /** Признак активности учётной записи. */
    private boolean enabled = true;

    /** Дата и время создания учётной записи. */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}