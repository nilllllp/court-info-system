package ru.university.court.server.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.court.server.entity.Participant;
import ru.university.court.server.service.ParticipantService;

import java.util.List;

/**
 * REST-контроллер участников судебных процессов.
 * <p>
 * Эндпоинты:
 * <ul>
 *   <li>{@code GET /api/participants?q=&asc=} — поиск;</li>
 *   <li>{@code GET /api/participants/{id}} — участник по id;</li>
 *   <li>{@code POST /api/participants} — создание;</li>
 *   <li>{@code PUT /api/participants/{id}} — обновление;</li>
 *   <li>{@code DELETE /api/participants/{id}} — удаление.</li>
 * </ul>
 *
 * @see ParticipantService
 */
@RestController
@RequestMapping("/api/participants")
public class ParticipantController {

    private final ParticipantService service;

    /**
     * @param service сервис участников
     */
    public ParticipantController(ParticipantService service) {
        this.service = service;
    }

    /**
     * Ищет участников по подстроке (ФИО, телефон, email).
     *
     * @param q   подстрока поиска
     * @param asc направление сортировки
     * @return список участников
     */
    @GetMapping
    public List<Participant> search(@RequestParam(defaultValue = "") String q,
                                    @RequestParam(defaultValue = "true") boolean asc) {
        return service.findAll(q, asc);
    }

    /**
     * Возвращает участника по идентификатору.
     *
     * @param id идентификатор
     * @return {@code 200} с участником или {@code 404}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Participant> getById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Создаёт нового участника.
     *
     * @param p участник в JSON
     * @return созданный участник
     */
    @PostMapping
    public Participant create(@RequestBody Participant p) {
        return service.save(p);
    }

    /**
     * Обновляет участника.
     *
     * @param id идентификатор
     * @param p  новые данные
     * @return обновлённый участник
     */
    @PutMapping("/{id}")
    public Participant update(@PathVariable Long id, @RequestBody Participant p) {
        p.setId(id);
        return service.save(p);
    }

    /**
     * Удаляет участника.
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