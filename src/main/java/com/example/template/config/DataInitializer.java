package com.example.template.config;

import com.example.template.entity.AppUser;
import com.example.template.entity.Category;
import com.example.template.entity.Role;
import com.example.template.enums.ItemStatus;
import com.example.template.enums.RoleName;
import com.example.template.repository.CategoryRepository;
import com.example.template.repository.RoleRepository;
import com.example.template.repository.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.demo-users:true}")
    private boolean seedDemoUsers;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.USER).build()));
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ADMIN).build()));

            createCategoryIfMissing("General", "Default category for quick testing");
            createCategoryIfMissing("Classic", "Useful when adapting to books, albums, movies or games");
            createCategoryIfMissing("Modern", "Another sample category for filtering");

            if (seedDemoUsers) {
                createUserIfMissing("admin", "admin@example.com", "admin123", Set.of(userRole, adminRole));
                createUserIfMissing("user", "user@example.com", "user123", Set.of(userRole));
            }
        };
    }

    private void createCategoryIfMissing(String name, String description) {
        if (!categoryRepository.existsByName(name)) {
            categoryRepository.save(Category.builder()
                .name(name)
                .description(description)
                .status(ItemStatus.ACTIVE)
                .build());
        }
    }

    private void createUserIfMissing(String username, String email, String password, Set<Role> roles) {
        if (!userRepository.existsByEmail(email)) {
            userRepository.save(AppUser.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .roles(roles)
                .blocked(false)
                .build());
        }
    }
}
