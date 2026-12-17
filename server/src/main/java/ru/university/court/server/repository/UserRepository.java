package ru.university.court.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.university.court.server.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA репозиторий для {@link User}.
 * <p>
 * Наследует {@link JpaRepository} — базовые CRUD-операции доступны
 * без реализации. Кастомные запросы — через {@code @Query}.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Ищет пользователя по логину.
     *
     * @param username логин
     * @return {@link Optional} с пользователем
     */
    Optional<User> findByUsername(String username);

    /**
     * Ищет пользователей по подстроке логина или ФИО.
     *
     * @param query подстрока поиска
     * @return список пользователей, упорядоченный по логину
     */
    @Query("""
            select u from User u
            where lower(u.username) like lower(concat('%', :q, '%'))
               or lower(u.fullName) like lower(concat('%', :q, '%'))
            order by u.username
            """)
    List<User> search(@Param("q") String query);
}