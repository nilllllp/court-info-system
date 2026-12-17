package ru.university.court.server.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Участник судебного процесса (физическое лицо).
 * <p>
 * Связан с делами через {@link CaseParticipant} (N:N с ролью).
 * Паспортные данные хранятся в открытом виде, что допустимо для
 * учебной системы; в промышленной эксплуатации потребовалось бы
 * шифрование и соответствие 152-ФЗ.
 *
 * @see CaseParticipant
 * @see ru.university.court.server.service.ParticipantService
 */
@Entity
@Table(name = "participants")
@Getter @Setter @NoArgsConstructor
public class Participant {

    /** Уникальный идентификатор. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ФИО. */
    @Column(name = "full_name", nullable = false)
    private String fullName;

    /** Дата рождения. */
    @Column(name = "birth_date")
    private LocalDate birthDate;

    /** Серия паспорта (4 цифры). */
    @Column(name = "passport_series", length = 4)
    private String passportSeries;

    /** Номер паспорта (6 цифр). */
    @Column(name = "passport_number", length = 6)
    private String passportNumber;

    /** Адрес. */
    private String address;

    /** Телефон. */
    private String phone;

    /** Email. */
    private String email;
}