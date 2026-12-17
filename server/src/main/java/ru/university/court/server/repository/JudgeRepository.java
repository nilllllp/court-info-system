package ru.university.court.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.university.court.server.entity.Judge;

import java.util.List;

/**
 * Spring Data JPA репозиторий для {@link Judge}.
 */
public interface JudgeRepository extends JpaRepository<Judge, Long> {

    /**
     * Возвращает всех судей с загруженными учётными записями,
     * упорядоченных по ФИО.
     *
     * @return список судей
     */
    @Query("select j from Judge j join fetch j.user order by j.user.fullName")
    List<Judge> findAllWithUser();
}