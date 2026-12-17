package ru.university.court.server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.Decision;
import ru.university.court.server.repository.DecisionRepository;

import java.util.List;
import java.util.Optional;

/**
 * Бизнес-логика для работы с судебными актами.
 *
 * @see DecisionRepository
 */
@Service
@Transactional
public class DecisionService {

    private final DecisionRepository repository;

    /**
     * @param repository репозиторий решений
     */
    public DecisionService(DecisionRepository repository) {
        this.repository = repository;
    }

    /**
     * Ищет судебные акты по подстроке.
     *
     * @param query подстрока; пустая — вернуть все
     * @param asc   направление сортировки (в текущей версии не используется)
     * @return список актов
     */
    public List<Decision> findAll(String query, boolean asc) {
        return repository.search(query == null ? "" : query);
    }

    /**
     * Возвращает акт по идентификатору.
     *
     * @param id идентификатор
     * @return {@link Optional} с актом
     */
    public Optional<Decision> findById(Long id) {
        return repository.findById(id);
    }

    /**
     * Сохраняет акт: создаёт новый или обновляет существующий.
     *
     * @param d акт
     * @return сохранённый акт
     */
    public Decision save(Decision d) {
        return repository.save(d);
    }

    /**
     * Удаляет акт по идентификатору.
     *
     * @param id идентификатор
     */
    public void delete(Long id) {
        repository.deleteById(id);
    }
}