package ru.university.court.server.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.court.server.entity.Hearing;
import ru.university.court.server.service.HearingService;

import java.util.List;

/**
 * REST-контроллер судебных заседаний.
 * <p>
 * Эндпоинты:
 * <ul>
 *   <li>{@code GET /api/hearings?q=&asc=} — поиск;</li>
 *   <li>{@code GET /api/hearings/{id}} — заседание по id;</li>
 *   <li>{@code POST /api/hearings} — создание;</li>
 *   <li>{@code PUT /api/hearings/{id}} — обновление;</li>
 *   <li>{@code DELETE /api/hearings/{id}} — удаление.</li>
 * </ul>
 *
 * @see HearingService
 */
@RestController
@RequestMapping("/api/hearings")
public class HearingController {

    private final HearingService service;

    /**
     * @param service сервис заседаний
     */
    public HearingController(HearingService service) {
        this.service = service;
    }

    /**
     * Ищет заседания по номеру дела, названию, кабинету.
     *
     * @param q   подстрока поиска
     * @param asc направление сортировки
     * @return список заседаний
     */
    @GetMapping
    public List<Hearing> search(@RequestParam(defaultValue = "") String q,
                                @RequestParam(defaultValue = "true") boolean asc) {
        return service.findAll(q, asc);
    }

    /**
     * Возвращает заседание по идентификатору.
     *
     * @param id идентификатор
     * @return {@code 200} или {@code 404}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Hearing> getById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Создаёт заседание.
     *
     * @param h заседание в JSON
     * @return созданное заседание
     */
    @PostMapping
    public Hearing create(@RequestBody Hearing h) {
        return service.save(h);
    }

    /**
     * Обновляет заседание.
     *
     * @param id идентификатор
     * @param h  новые данные
     * @return обновлённое заседание
     */
    @PutMapping("/{id}")
    public Hearing update(@PathVariable Long id, @RequestBody Hearing h) {
        h.setId(id);
        return service.save(h);
    }

    /**
     * Удаляет заседание.
     *
     * @param id идентификатор
     * @return {@code 204 No Content}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}