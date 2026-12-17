package ru.university.court.server.config;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.university.court.server.entity.User;
import ru.university.court.server.entity.enums.Role;
import ru.university.court.server.repository.UserRepository;

/**
 * Создаёт администратора admin/admin при первом запуске.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPasswordHash(BCrypt.hashpw("admin", BCrypt.gensalt()));
                admin.setFullName("Администратор системы");
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }
        };
    }
}