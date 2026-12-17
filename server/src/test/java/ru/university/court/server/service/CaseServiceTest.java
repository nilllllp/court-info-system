package ru.university.court.server.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.CourtCase;
import ru.university.court.server.entity.enums.CaseStatus;
import ru.university.court.server.repository.CourtCaseRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты {@link CaseService}.
 * <p>
 * Используют H2 in-memory ({@code application-test.yml}) и
 * {@link Transactional} — изменения откатываются после каждого теста.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CaseServiceTest {

    @Autowired private CaseService service;
    @Autowired private CourtCaseRepository repository;

    /**
     * Сохранение нового дела присваивает id.
     */
    @Test
    void save_createsCase() {
        CourtCase c = new CourtCase();
        c.setCaseNumber("T-001");
        c.setCategory("X");
        c.setTitle("Y");
        c.setStatus(CaseStatus.IN_PROGRESS);
        c.setReceivedDate(LocalDate.now());
        CourtCase saved = service.save(c);
        assertNotNull(saved.getId());
        assertEquals("T-001", saved.getCaseNumber());
    }

    /**
     * Удаление дела убирает его из репозитория.
     */
    @Test
    void delete_removesCase() {
        CourtCase c = new CourtCase();
        c.setCaseNumber("T-002");
        c.setCategory("X");
        c.setTitle("Y");
        c.setReceivedDate(LocalDate.now());
        service.save(c);
        service.delete(c.getId());
        assertTrue(repository.findById(c.getId()).isEmpty());
    }
}