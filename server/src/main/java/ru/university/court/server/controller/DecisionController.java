package ru.university.court.server.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.court.server.entity.Decision;
import ru.university.court.server.service.DecisionService;

import java.util.List;

/**
 * REST-контроллер судебных актов.
 * <p>
 * Эндпоинты:
 * <ul>
 *   <li>{@code GET /api/decisions?q=&asc=} — поиск;</li>
 *   <li>{@code GET /api/decisions/{id}} — акт по id;</li>
 *   <li>{@code POST /api/decisions} — создание;</li>
 *   <li>{@code PUT /api/decisions/{id}} — обновление;</li>
 *   <li>{@code DELETE /api/decisions/{id}} — удаление.</li>
 * </ul>
 *
 * @see DecisionService
 */
@RestController
@RequestMapping("/api/decisions")
public class DecisionController {

    private final DecisionService service;

    /**
     * @param service сервис решений
     */
    public DecisionController(DecisionService service) {
        this.service = service;
    }

    /**
     * Ищет судебные акты по номеру дела и содержанию.
     *
     * @param q   подстрока поиска
     * @param asc направление сортировки
     * @return список актов
     */
    @GetMapping
    public List<Decision> search(@RequestParam(defaultValue = "") String q,
                                 @RequestParam(defaultValue = "false") boolean asc) {
        return service.findAll(q, asc);
    }

    /**
     * Возвращает акт по идентификатору.
     *
     * @param id идентификатор
     * @return {@code 200} или {@code 404}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Decision> getById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Создаёт судебный акт.
     *
     * @param d акт в JSON
     * @return созданный акт
     */
    @PostMapping
    public Decision create(@RequestBody Decision d) {
        return service.save(d);
    }

    /**
     * Обновляет судебный акт.
     *
     * @param id идентификатор
     * @param d  новые данные
     * @return обновлённый акт
     */
    @PutMapping("/{id}")
    public Decision update(@PathVariable Long id, @RequestBody Decision d) {
        d.setId(id);
        return service.save(d);
    }

    /**
     * Удаляет судебный акт.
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