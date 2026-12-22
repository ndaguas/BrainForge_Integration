package com.uce.brainForge.backEnd.identity.infrastructure.config;

import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InitialAdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialAdminSeeder.class);

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFullName;

    public InitialAdminSeeder(UserRepository userRepository,
                              PasswordHasher passwordHasher,
                              @Value("${initial.admin.email:admin@brainforge.local}") String adminEmail,
                              @Value("${initial.admin.password:Admin123*Secret}") String adminPassword,
                              @Value("${initial.admin.full-name:BrainForge Administrator}") String adminFullName) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFullName = adminFullName;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.countActiveByRole(UserRole.ADMIN) > 0) {
            return;
        }
        Email email = Email.of(adminEmail);
        if (userRepository.existsByEmail(email)) {
            log.info("Initial admin email '{}' already exists; skipping bootstrap seed", email.value());
            return;
        }
        User admin = User.createNew(
                email.value(),
                passwordHasher.encode(adminPassword),
                adminFullName,
                UserRole.ADMIN,
                null,
                null,
                null,
                null,
                null,
                true,
                false
        );
        userRepository.save(admin);
        log.info("Bootstrapped initial ADMIN account with email '{}'", email.value());
    }
}
