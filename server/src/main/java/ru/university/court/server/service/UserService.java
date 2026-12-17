package ru.university.court.server.service;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.court.server.entity.User;
import ru.university.court.server.entity.enums.Role;
import ru.university.court.server.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/**
 * Управление учётными записями.
 */
@Service
@Transactional
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> findAll(String query) {
        return repository.search(query == null ? "" : query);
    }

    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }

    public User create(User u) {
        u.setPasswordHash(BCrypt.hashpw(u.getPasswordHash(), BCrypt.gensalt()));
        return repository.save(u);
    }

    public User changeRole(Long id, String role) {
        User u = repository.findById(id).orElseThrow();
        u.setRole(Role.valueOf(role));
        return repository.save(u);
    }

    public User setEnabled(Long id, boolean enabled) {
        User u = repository.findById(id).orElseThrow();
        u.setEnabled(enabled);
        return repository.save(u);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}