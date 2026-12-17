package ru.university.court.server.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Судья. Связан с учётной записью {@link User} отношением 1:1.
 * <p>
 * Запись в таблице {@code judges} создаётся вручную через SQL;
 * вкладка «Судьи» — направление развития.
 *
 * @see User
 * @see ru.university.court.server.service.JudgeService
 */
@Entity
@Table(name = "judges")
@Getter @Setter @NoArgsConstructor
public class Judge {

    /** Уникальный идентификатор. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Учётная запись судьи. Уникальна (1:1). */
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    /** Специализация (гражданские, уголовные, административные). */
    private String specialization;

    /** Номер кабинета. */
    private String courtroom;

    /**
     * Возвращает ФИО судьи для отображения в {@code ComboBox<Judge>}.
     *
     * @return ФИО судьи или строка «Судья», если учётная запись не задана
     */
    @Override
    public String toString() {
        return user == null ? "Судья" : user.getFullName();
    }
}