package ru.university.court.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.university.court.server.entity.Decision;

import java.util.List;

/**
 * Spring Data JPA репозиторий для {@link Decision}.
 */
public interface DecisionRepository extends JpaRepository<Decision, Long> {

    /**
     * Ищет судебные акты по номеру дела или содержанию.
     *
     * @param query подстрока поиска
     * @return список актов, упорядоченный по дате
     */
    @Query("""
            select d from Decision d
            join fetch d.courtCase c
            left join fetch d.judge j
            left join j.user
            where lower(c.caseNumber) like lower(concat('%', :q, '%'))
               or lower(d.content) like lower(concat('%', :q, '%'))
            order by d.date
            """)
    List<Decision> search(@Param("q") String query);
}