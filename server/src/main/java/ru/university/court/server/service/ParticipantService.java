package ru.university.court.server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.Participant;
import ru.university.court.server.repository.ParticipantRepository;

import java.util.List;
import java.util.Optional;

/**
 * Бизнес-логика для работы с участниками судебных процессов.
 * <p>
 * Помечен {@link Service} и {@link Transactional} — управление
 * транзакциями через Spring.
 *
 * @see ParticipantRepository
 */
@Service
@Transactional
public class ParticipantService {

    private final ParticipantRepository repository;

    /**
     * @param repository репозиторий участников
     */
    public ParticipantService(ParticipantRepository repository) {
        this.repository = repository;
    }

    /**
     * Ищет участников по подстроке.
     *
     * @param query подстрока; пустая — вернуть всех
     * @param asc   направление сортировки (в текущей версии не используется)
     * @return список участников
     */
    public List<Participant> findAll(String query, boolean asc) {
        return repository.search(query == null ? "" : query);
    }

    /**
     * Возвращает участника по идентификатору.
     *
     * @param id идентификатор
     * @return {@link Optional} с участником
     */
    public Optional<Participant> findById(Long id) {
        return repository.findById(id);
    }

    /**
     * Сохраняет участника: создаёт нового или обновляет существующего.
     *
     * @param p участник
     * @return сохранённый участник
     */
    public Participant save(Participant p) {
        return repository.save(p);
    }

    /**
     * Удаляет участника по идентификатору.
     *
     * @param id идентификатор
     */
    public void delete(Long id) {
        repository.deleteById(id);
    }
}