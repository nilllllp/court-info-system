package ru.university.court.server.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.CourtCase;
import ru.university.court.server.entity.Hearing;
import ru.university.court.server.entity.enums.HearingStatus;
import ru.university.court.server.repository.CourtCaseRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты {@link HearingService}.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HearingServiceTest {

    @Autowired private HearingService service;
    @Autowired private CourtCaseRepository caseRepository;

    /**
     * Сохранение заседания присваивает id.
     */
    @Test
    void save_createsHearing() {
        CourtCase c = new CourtCase();
        c.setCaseNumber("HT-001");
        c.setCategory("X");
        c.setTitle("Y");
        c.setReceivedDate(LocalDate.now());
        caseRepository.save(c);

        Hearing h = new Hearing();
        h.setCourtCase(c);
        h.setScheduledAt(LocalDateTime.now().plusDays(1));
        h.setCourtroom("101");
        h.setStatus(HearingStatus.SCHEDULED);
        Hearing saved = service.save(h);
        assertNotNull(saved.getId());
        assertEquals("101", saved.getCourtroom());
    }
}