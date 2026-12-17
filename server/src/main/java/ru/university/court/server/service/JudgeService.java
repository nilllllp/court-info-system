package ru.university.court.server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.Judge;
import ru.university.court.server.repository.JudgeRepository;

import java.util.List;

/**
 * Справочник судей для выпадающих списков в UI.
 *
 * @see JudgeRepository
 */
@Service
@Transactional(readOnly = true)
public class JudgeService {

    private final JudgeRepository repository;

    /**
     * @param repository репозиторий судей
     */
    public JudgeService(JudgeRepository repository) {
        this.repository = repository;
    }

    /**
     * Возвращает всех судей с загруженными учётными записями.
     *
     * @return список судей
     */
    public List<Judge> findAll() {
        return repository.findAllWithUser();
    }
}