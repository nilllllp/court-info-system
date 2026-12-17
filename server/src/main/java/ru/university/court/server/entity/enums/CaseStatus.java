package ru.university.court.server.entity.enums;

/**
 * Статус судебного дела.
 * <p>
 * Используется в {@link ru.university.court.server.entity.CourtCase#getStatus()}
 * и в статистике.
 */
public enum CaseStatus {

    /** Дело находится в производстве. */
    IN_PROGRESS,

    /** Дело рассмотрено. */
    CONSIDERED,

    /** Производство приостановлено. */
    SUSPENDED,

    /** Дело передано в другой суд. */
    TRANSFERRED
}