package ru.university.court.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.university.court.server.entity.Hearing;

import java.util.List;

/**
 * Spring Data JPA репозиторий для {@link Hearing}.
 */
public interface HearingRepository extends JpaRepository<Hearing, Long> {

    /**
     * Ищет заседания по номеру дела, названию или кабинету.
     *
     * @param query подстрока поиска
     * @return список заседаний, упорядоченный по дате
     */
    @Query("""
            select h from Hearing h
            join fetch h.courtCase c
            left join fetch h.judge j
            left join j.user
            where lower(c.caseNumber) like lower(concat('%', :q, '%'))
               or lower(c.title) like lower(concat('%', :q, '%'))
               or lower(h.courtroom) like lower(concat('%', :q, '%'))
            order by h.scheduledAt
            """)
    List<Hearing> search(@Param("q") String query);
}