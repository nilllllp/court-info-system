package ru.university.court.server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.CourtCase;
import ru.university.court.server.repository.CourtCaseRepository;

import java.util.List;
import java.util.Optional;

/**
 * Бизнес-логика для работы с судебными делами.
 * <p>
 * Помечен {@link Service} (бин Spring) и {@link Transactional}
 * (управление транзакциями через Spring). Ручной
 * {@code begin/commit/rollback} не используется.
 *
 * @see CourtCaseRepository
 * @see ru.university.court.server.controller.CaseController
 */
@Service
@Transactional
public class CaseService {

    private final CourtCaseRepository repository;

    /**
     * @param repository репозиторий дел
     */
    public CaseService(CourtCaseRepository repository) {
        this.repository = repository;
    }

    /**
     * Ищет дела по подстроке.
     *
     * @param query     подстрока; пустая — вернуть все
     * @param sortField поле сортировки (в текущей версии не используется)
     * @param asc       направление (в текущей версии не используется)
     * @return список дел
     */
    public List<CourtCase> search(String query, String sortField, boolean asc) {
        return repository.search(query == null ? "" : query);
    }

    /**
     * Возвращает дело по идентификатору.
     *
     * @param id идентификатор
     * @return {@link Optional} с делом
     */
    public Optional<CourtCase> findById(Long id) {
        return repository.findById(id);
    }

    /**
     * Сохраняет дело: создаёт новое или обновляет существующее.
     *
     * @param c дело
     * @return сохранённое дело
     */
    public CourtCase save(CourtCase c) {
        return repository.save(c);
    }

    /**
     * Удаляет дело по идентификатору.
     *
     * @param id идентификатор
     */
    public void delete(Long id) {
        repository.deleteById(id);
    }
}