package ru.university.court.server.controller;

import org.springframework.web.bind.annotation.*;
import ru.university.court.server.service.StatisticsService;

import java.util.Map;

/**
 * REST-контроллер статистики.
 * <p>
 * Эндпоинты:
 * <ul>
 *   <li>{@code GET /api/statistics/users} — количество пользователей;</li>
 *   <li>{@code GET /api/statistics/cases-by-status} — дела по статусам;</li>
 *   <li>{@code GET /api/statistics/average-days} — среднее время до заседания.</li>
 * </ul>
 *
 * @see StatisticsService
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService service;

    /**
     * @param service сервис статистики
     */
    public StatisticsController(StatisticsService service) {
        this.service = service;
    }

    /**
     * @return JSON {@code {"count": N}}
     */
    @GetMapping("/users")
    public Map<String, Long> countUsers() {
        return Map.of("count", service.countUsers());
    }

    /**
     * @return JSON {@code {"IN_PROGRESS": N, "CONSIDERED": M, ...}}
     */
    @GetMapping("/cases-by-status")
    public Map<String, Long> countCasesByStatus() {
        return service.countCasesByStatus();
    }

    /**
     * @return JSON {@code {"averageDays": X.X}}
     */
    @GetMapping("/average-days")
    public Map<String, Double> averageDays() {
        return Map.of("averageDays", service.averageDaysToFirstHearing());
    }
}