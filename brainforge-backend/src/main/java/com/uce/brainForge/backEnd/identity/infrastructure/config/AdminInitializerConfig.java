package com.uce.brainForge.backEnd.identity.infrastructure.config;

import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminInitializerConfig {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializerConfig.class);
    private static final String DEFAULT_ADMIN_EMAIL = "admin@brainforge.com";

    private final String initialAdminPassword;

    public AdminInitializerConfig(@Value("${initial.admin.password:Admin123*Secret}") String initialAdminPassword) {
        this.initialAdminPassword = initialAdminPassword;
    }

    @Bean
    public CommandLineRunner initializeDefaultAdmin(UserRepository userRepository, PasswordHasher passwordHasher) {
        return args -> {
            if (userRepository.countActiveByRole(UserRole.ADMIN) > 0) {
                log.info("Active administrator already exists; skipping default admin initialization");
                return;
            }
            Email email = Email.of(DEFAULT_ADMIN_EMAIL);
            if (userRepository.existsByEmail(email)) {
                return;
            }
            User admin = User.createNew(
                    email.value(),
                    passwordHasher.encode(initialAdminPassword),
                    "BrainForge Administrator",
                    UserRole.ADMIN,
                    null,
                    null,
                    null,
                    null,
                    null,
                    true,
                    true
            );
            userRepository.save(admin);
            log.info("Default administrator account initialized ({})", DEFAULT_ADMIN_EMAIL);
        };
    }
}
