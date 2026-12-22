package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.EmailSender;
import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.identity.application.command.dto.RegisterUserCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RegisterUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.identity.domain.exception.EmailAlreadyExistsException;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.Gender;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class RegisterUserUseCaseImpl implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final PasswordHasher passwordHasher;
    private final EmailSender emailSender;
    private final OrganizationReferencePort organizationReferencePort;

    public RegisterUserUseCaseImpl(UserRepository userRepository,
                                   OtpRepository otpRepository,
                                   PasswordHasher passwordHasher,
                                   EmailSender emailSender,
                                   OrganizationReferencePort organizationReferencePort) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordHasher = passwordHasher;
        this.emailSender = emailSender;
        this.organizationReferencePort = organizationReferencePort;
    }

    @Override
    @Transactional
    public User execute(RegisterUserCommand command) {
        Email email = Email.of(command.email());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email.value());
        }
        IdentityCommandSupport.validateOrganizationRefs(command.institutionId(), command.departmentId(), organizationReferencePort);
        IdentityCommandSupport.validatePasswordStrength(command.password());

        Gender gender = Gender.fromDbValue(command.gender());
        User newUser = User.createNew(
                email.value(),
                passwordHasher.encode(command.password()),
                command.fullName(),
                command.role(),
                command.institutionId(),
                command.departmentId(),
                command.fotoPerfil(),
                command.birthDate(),
                gender,
                command.skipEmailVerification(),
                command.passwordChangeRequired()
        );
        User saved = userRepository.save(newUser);

        if (!saved.isEmailVerified()) {
            IdentityCommandSupport.issueAndSendOtp(saved, OtpPurpose.EMAIL_VERIFICATION, otpRepository, passwordHasher, emailSender);
        }
        return saved;
    }
}
