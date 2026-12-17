package ru.university.court.server.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты {@link StatisticsService}.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StatisticsServiceTest {

    @Autowired private StatisticsService service;

    /**
     * Количество пользователей не отрицательно.
     */
    @Test
    void countUsers_returnsNonNegative() {
        assertTrue(service.countUsers() >= 0);
    }

    /**
     * Карта статусов не {@code null}.
     */
    @Test
    void countCasesByStatus_returnsMap() {
        assertNotNull(service.countCasesByStatus());
    }

    /**
     * Среднее время не отрицательно.
     */
    @Test
    void averageDaysToFirstHearing_returnsNonNegative() {
        assertTrue(service.averageDaysToFirstHearing() >= 0);
    }
}