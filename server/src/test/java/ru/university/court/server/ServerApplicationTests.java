package ru.university.court.server;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Тест загрузки контекста Spring Boot.
 * <p>
 * Проверяет, что все бины (контроллеры, сервисы, репозитории,
 * JWT-компоненты) корректно создаются.
 */
@SpringBootTest
@ActiveProfiles("test")
class ServerApplicationTests {

    /**
     * Контекст Spring Boot загружается без ошибок.
     */
    @Test
    void contextLoads() {
        // если контекст не загрузится — тест упадёт
    }
}