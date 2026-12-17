package ru.university.court.server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.CourtCase;
import ru.university.court.server.entity.Hearing;
import ru.university.court.server.repository.CourtCaseRepository;
import ru.university.court.server.repository.UserRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Статистические показатели для страницы «Статистика».
 * <p>
 * Реализует три запроса:
 * <ul>
 *   <li>{@link #countUsers()} — общее количество пользователей;</li>
 *   <li>{@link #countCasesByStatus()} — распределение дел по статусам;</li>
 *   <li>{@link #averageDaysToFirstHearing()} — среднее время от
 *       регистрации дела до первого заседания.</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private final UserRepository userRepository;
    private final CourtCaseRepository caseRepository;

    /**
     * @param userRepository репозиторий пользователей
     * @param caseRepository репозиторий дел
     */
    public StatisticsService(UserRepository userRepository,
                             CourtCaseRepository caseRepository) {
        this.userRepository = userRepository;
        this.caseRepository = caseRepository;
    }

    /**
     * @return общее количество пользователей
     */
    public long countUsers() {
        return userRepository.count();
    }

    /**
     * @return карта «статус — количество»
     */
    public Map<String, Long> countCasesByStatus() {
        List<CourtCase> all = caseRepository.findAll();
        Map<String, Long> result = new LinkedHashMap<>();
        for (CourtCase c : all) {
            result.merge(c.getStatus().name(), 1L, Long::sum);
        }
        return result;
    }

    /**
     * Вычисляет среднее время (в днях) от даты поступления дела
     * до даты первого заседания.
     *
     * @return среднее время в днях; {@code 0.0}, если данных нет
     */
    public double averageDaysToFirstHearing() {
        List<CourtCase> cases = caseRepository.findAll();
        List<Long> days = new ArrayList<>();
        for (CourtCase c : cases) {
            LocalDateTime first = c.getHearings().stream()
                    .map(Hearing::getScheduledAt)
                    .filter(Objects::nonNull)
                    .min(LocalDateTime::compareTo)
                    .orElse(null);
            if (first != null && c.getReceivedDate() != null) {
                long d = Duration.between(
                        c.getReceivedDate().atStartOfDay(), first).toDays();
                if (d >= 0) days.add(d);
            }
        }
        return days.stream().mapToLong(Long::longValue).average().orElse(0);
    }
}