package ru.university.court.server.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.court.server.entity.CourtCase;
import ru.university.court.server.service.CaseService;

import java.util.List;

/**
 * REST-контроллер судебных дел.
 * <p>
 * Эндпоинты:
 * <ul>
 *   <li>{@code GET /api/cases?q=&sort=&asc=} — поиск;</li>
 *   <li>{@code GET /api/cases/{id}} — дело по id;</li>
 *   <li>{@code POST /api/cases} — создание;</li>
 *   <li>{@code PUT /api/cases/{id}} — обновление;</li>
 *   <li>{@code DELETE /api/cases/{id}} — удаление.</li>
 * </ul>
 *
 * @see CaseService
 */
@RestController
@RequestMapping("/api/cases")
public class CaseController {

    private final CaseService caseService;

    /**
     * @param caseService сервис дел
     */
    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    /**
     * Ищет дела по подстроке и сортирует.
     *
     * @param q    подстрока поиска (по умолчанию пустая)
     * @param sort поле сортировки (по умолчанию {@code receivedDate})
     * @param asc  направление (по умолчанию {@code false})
     * @return список дел
     */
    @GetMapping
    public List<CourtCase> search(@RequestParam(defaultValue = "") String q,
                                  @RequestParam(defaultValue = "receivedDate") String sort,
                                  @RequestParam(defaultValue = "false") boolean asc) {
        return caseService.search(q, sort, asc);
    }

    /**
     * Возвращает дело по идентификатору.
     *
     * @param id идентификатор
     * @return {@code 200} с делом или {@code 404}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CourtCase> getById(@PathVariable Long id) {
        return caseService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Создаёт новое дело.
     *
     * @param c дело в JSON
     * @return созданное дело
     */
    @PostMapping
    public CourtCase create(@RequestBody CourtCase c) {
        return caseService.save(c);
    }

    /**
     * Обновляет существующее дело.
     *
     * @param id идентификатор
     * @param c  новые данные
     * @return обновлённое дело
     */
    @PutMapping("/{id}")
    public CourtCase update(@PathVariable Long id, @RequestBody CourtCase c) {
        c.setId(id);
        return caseService.save(c);
    }

    /**
     * Удаляет дело.
     *
     * @param id идентификатор
     * @return {@code 204 No Content}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        caseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}