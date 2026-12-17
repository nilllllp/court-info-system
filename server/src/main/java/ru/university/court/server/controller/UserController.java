package ru.university.court.server.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.court.server.entity.User;
import ru.university.court.server.entity.enums.Role;
import ru.university.court.server.service.UserService;

import java.util.List;
import java.util.Map;

/**
 * REST-контроллер управления пользователями.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<User> search(@RequestParam(defaultValue = "") String q) {
        return service.findAll(q);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public User create(@RequestBody Map<String, String> body) {
        User u = new User();
        u.setUsername(body.get("username"));
        u.setPasswordHash(body.get("password")); // хэшируется в UserService.create
        u.setFullName(body.get("fullName"));
        u.setEmail(body.get("email"));
        u.setRole(Role.valueOf(body.get("role")));
        return service.create(u);
    }

    @PutMapping("/{id}/role")
    public User changeRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.changeRole(id, body.get("role"));
    }

    @PutMapping("/{id}/enabled")
    public User setEnabled(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return service.setEnabled(id, body.get("enabled"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}