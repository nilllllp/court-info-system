package ru.university.court.server.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.university.court.server.entity.CourtCase;
import ru.university.court.server.security.JwtFilter;
import ru.university.court.server.security.SecurityConfig;
import ru.university.court.server.service.CaseService;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Тесты {@link CaseController} через {@link MockMvc}.
 * <p>
 * Используется срез {@link WebMvcTest} — поднимается только веб-слой
 * (контроллер, Jackson, MockMvc). Сервис {@link CaseService} заменён
 * заглушкой {@link MockBean}.
 * <p>
 * <b>Особенности:</b>
 * <ul>
 *   <li>{@link Import} {@link SecurityConfig} — чтобы проверить, что
 *       контроллер зарегистрирован в цепочке безопасности;</li>
 *   <li>{@link MockBean} {@link JwtFilter} — заглушка для фильтра,
 *       требуется конструктором {@link SecurityConfig};</li>
 *   <li>{@link AutoConfigureMockMvc#addFilters()} = {@code false} —
 *       отключает выполнение фильтров в MockMvc, чтобы запросы
 *       доходили до контроллера без проверки JWT (иначе
 *       {@code AuthorizationFilter} вернёт {@code 403});</li>
 *   <li>для примитивного {@code boolean} в {@code search} используется
 *       {@code anyBoolean()}, а не {@code any()} — иначе Mockito
 *       возвращает {@code null} и при распаковке возникает
 *       {@link NullPointerException}.</li>
 * </ul>
 *
 * @see CaseController
 * @see CaseService
 * @see SecurityConfig
 */
@WebMvcTest(CaseController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class CaseControllerTest {

    /** MockMvc для имитации HTTP-запросов. */
    @Autowired
    private MockMvc mockMvc;

    /** ObjectMapper для сериализации тел запросов. */
    @Autowired
    private ObjectMapper objectMapper;

    /** Заглушка сервиса дел. */
    @MockBean
    private CaseService caseService;

    /**
     * Заглушка {@link JwtFilter}. Требуется конструктором
     * {@link SecurityConfig}; при {@code addFilters = false} не вызывается.
     */
    @MockBean
    private JwtFilter jwtFilter;

    /**
     * {@code GET /api/cases} возвращает список дел.
     * <p>
     * Проверяет: статус {@code 200}, JSON-массив содержит элемент
     * с {@code caseNumber = "A-001"}.
     */
    @Test
    void search_returnsCases() throws Exception {
        CourtCase c = new CourtCase();
        c.setId(1L);
        c.setCaseNumber("A-001");

        when(caseService.search(anyString(), anyString(), anyBoolean()))
                .thenReturn(List.of(c));

        mockMvc.perform(get("/api/cases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].caseNumber").value("A-001"));
    }

    /**
     * {@code POST /api/cases} возвращает созданное дело.
     * <p>
     * Проверяет: статус {@code 200}, в теле ответа есть
     * {@code caseNumber = "A-002"}.
     */
    @Test
    void create_returnsCreated() throws Exception {
        CourtCase c = new CourtCase();
        c.setId(2L);
        c.setCaseNumber("A-002");

        when(caseService.save(any(CourtCase.class))).thenReturn(c);

        mockMvc.perform(post("/api/cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(c)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caseNumber").value("A-002"));
    }

    /**
     * {@code GET /api/cases/{id}} возвращает {@code 404}, если дела нет.
     */
    @Test
    void getById_returnsNotFound_whenMissing() throws Exception {
        when(caseService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/cases/999"))
                .andExpect(status().isNotFound());
    }
}