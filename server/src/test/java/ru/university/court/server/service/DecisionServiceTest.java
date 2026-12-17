package ru.university.court.server.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.CourtCase;
import ru.university.court.server.entity.Decision;
import ru.university.court.server.entity.enums.DecisionType;
import ru.university.court.server.repository.CourtCaseRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты {@link DecisionService}.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DecisionServiceTest {

    @Autowired private DecisionService service;
    @Autowired private CourtCaseRepository caseRepository;

    /**
     * Сохранение решения присваивает id.
     */
    @Test
    void save_and_find() {
        CourtCase c = new CourtCase();
        c.setCaseNumber("DT-001");
        c.setCategory("X");
        c.setTitle("Y");
        c.setReceivedDate(LocalDate.now());
        caseRepository.save(c);

        Decision d = new Decision();
        d.setCourtCase(c);
        d.setType(DecisionType.DECISION);
        d.setDate(LocalDate.now());
        d.setContent("Тестовое решение");
        Decision saved = service.save(d);
        assertNotNull(saved.getId());
        assertEquals("Тестовое решение", saved.getContent());
    }
}