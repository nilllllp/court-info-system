package ru.university.court.server.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.Participant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты {@link ParticipantService}.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ParticipantServiceTest {

    @Autowired private ParticipantService service;

    /**
     * Сохранение участника присваивает id.
     */
    @Test
    void save_and_find() {
        Participant p = new Participant();
        p.setFullName("Тестовый Участник");
        Participant saved = service.save(p);
        assertNotNull(saved.getId());
        assertEquals("Тестовый Участник", saved.getFullName());
    }
}