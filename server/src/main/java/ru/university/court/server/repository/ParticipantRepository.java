package ru.university.court.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.university.court.server.entity.Participant;

import java.util.List;

/**
 * Spring Data JPA репозиторий для {@link Participant}.
 */
public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    /**
     * Ищет участников по ФИО, телефону или email.
     *
     * @param query подстрока поиска
     * @return список участников, упорядоченный по ФИО
     */
    @Query("""
            select p from Participant p
            where lower(p.fullName) like lower(concat('%', :q, '%'))
               or p.phone like concat('%', :q, '%')
               or lower(p.email) like lower(concat('%', :q, '%'))
            order by p.fullName
            """)
    List<Participant> search(@Param("q") String query);
}