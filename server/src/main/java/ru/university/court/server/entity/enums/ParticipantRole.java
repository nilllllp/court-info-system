package ru.university.court.server.entity.enums;

/**
 * Роль участника в конкретном деле.
 *
 * @see ru.university.court.server.entity.CaseParticipant#getRole()
 */
public enum ParticipantRole {

    /** Истец. */
    PLAINTIFF,

    /** Ответчик. */
    DEFENDANT,

    /** Третье лицо. */
    THIRD_PARTY,

    /** Обвиняемый. */
    ACCUSED,

    /** Потерпевший. */
    VICTIM,

    /** Представитель. */
    REPRESENTATIVE
}