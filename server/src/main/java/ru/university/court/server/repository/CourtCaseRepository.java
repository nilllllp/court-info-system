package ru.university.court.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.university.court.server.entity.CourtCase;

import java.util.List;

/**
 * Spring Data JPA репозиторий для {@link CourtCase}.
 * <p>
 * Наследует {@link JpaRepository} — базовые CRUD-операции
 * ({@code save}, {@code findById}, {@code findAll}, {@code deleteById})
 * доступны без реализации.
 * <p>
 * Кастомный запрос {@link #search(String)} — поиск по номеру,
 * названию, категории и ФИО участника (через {@code left join}).
 */
public interface CourtCaseRepository extends JpaRepository<CourtCase, Long> {

    /**
     * Ищет дела по подстроке.
     *
     * @param query подстрока поиска
     * @return список дел, удовлетворяющих условию
     */
    @Query("""
            select distinct c from CourtCase c
            left join c.participants cp
            left join cp.participant p
            where lower(c.caseNumber) like lower(concat('%', :q, '%'))
               or lower(c.title) like lower(concat('%', :q, '%'))
               or lower(c.category) like lower(concat('%', :q, '%'))
               or lower(p.fullName) like lower(concat('%', :q, '%'))
            """)
    List<CourtCase> search(@Param("q") String query);
}