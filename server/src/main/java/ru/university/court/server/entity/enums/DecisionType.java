package ru.university.court.server.entity.enums;

/**
 * Тип судебного акта.
 *
 * @see ru.university.court.server.entity.Decision#getType()
 */
public enum DecisionType {

    /** Решение по существу спора. */
    DECISION,

    /** Определение (процессуальное). */
    RULING,

    /** Приговор по уголовному делу. */
    VERDICT
}