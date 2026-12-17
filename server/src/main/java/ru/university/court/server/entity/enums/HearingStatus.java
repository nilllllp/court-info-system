package ru.university.court.server.entity.enums;

/**
 * Статус судебного заседания.
 *
 * @see ru.university.court.server.entity.Hearing#getStatus()
 */
public enum HearingStatus {

    /** Заседание назначено. */
    SCHEDULED,

    /** Заседание проведено. */
    HELD,

    /** Заседание отложено. */
    POSTPONED,

    /** Заседание отменено. */
    CANCELLED
}