package ru.university.court.server.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.Judge;
import ru.university.court.server.entity.User;
import ru.university.court.server.entity.enums.Role;
import ru.university.court.server.repository.JudgeRepository;
import ru.university.court.server.repository.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты {@link JudgeService}.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class JudgeServiceTest {

    @Autowired private JudgeService judgeService;
    @Autowired private JudgeRepository judgeRepository;
    @Autowired private UserRepository userRepository;

    /**
     * {@code findAll()} возвращает судью с загруженной учётной записью.
     */
    @Test
    void findAll_returnsJudgesWithUser() {
        User u = new User();
        u.setUsername("judge_test");
        u.setFullName("Тестовый Судья");
        u.setPasswordHash("hash");
        u.setRole(Role.JUDGE);
        userRepository.save(u);

        Judge j = new Judge();
        j.setUser(u);
        j.setSpecialization("Гражданские");
        j.setCourtroom("101");
        judgeRepository.save(j);

        List<Judge> all = judgeService.findAll();
        assertTrue(all.stream()
                .anyMatch(x -> "Тестовый Судья".equals(x.getUser().getFullName())));
    }
}