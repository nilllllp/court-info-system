package ru.university.court.server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.Hearing;
import ru.university.court.server.repository.HearingRepository;

import java.util.List;
import java.util.Optional;

/**
 * Бизнес-логика для работы с судебными заседаниями.
 *
 * @see HearingRepository
 */
@Service
@Transactional
public class HearingService {

    private final HearingRepository repository;

    /**
     * @param repository репозиторий заседаний
     */
    public HearingService(HearingRepository repository) {
        this.repository = repository;
    }

    /**
     * Ищет заседания по подстроке.
     *
     * @param query подстрока; пустая — вернуть все
     * @param asc   направление сортировки (в текущей версии не используется)
     * @return список заседаний
     */
    public List<Hearing> findAll(String query, boolean asc) {
        return repository.search(query == null ? "" : query);
    }

    /**
     * Возвращает заседание по идентификатору.
     *
     * @param id идентификатор
     * @return {@link Optional} с заседанием
     */
    public Optional<Hearing> findById(Long id) {
        return repository.findById(id);
    }

    /**
     * Сохраняет заседание: создаёт новое или обновляет существующее.
     *
     * @param h заседание
     * @return сохранённое заседание
     */
    public Hearing save(Hearing h) {
        return repository.save(h);
    }

    /**
     * Удаляет заседание по идентификатору.
     *
     * @param id идентификатор
     */
    public void delete(Long id) {
        repository.deleteById(id);
    }
}