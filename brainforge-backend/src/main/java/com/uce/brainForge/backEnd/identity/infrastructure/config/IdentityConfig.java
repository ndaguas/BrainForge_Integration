package com.uce.brainForge.backEnd.identity.infrastructure.config;

import com.uce.brainForge.backEnd.common.application.port.out.EmailSender;
import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.application.port.out.TokenServicePort;
import com.uce.brainForge.backEnd.identity.application.command.port.in.AdminUpdateUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ApproveAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ChangeUserPasswordUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.DeleteUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.DeleteUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LoginUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LogoutAllSessionsUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LogoutUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.MergeUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RefreshTokenUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RegisterUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RejectAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ReplaceUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RequestPasswordResetUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ResendVerificationOtpUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ResetPasswordUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.SubmitAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.UpdateUserPrivilegesUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.UpdateUserProfileUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.in.VerifyEmailOtpUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.identity.application.command.usecase.AdminUpdateUserUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.ApproveAccessRequestUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.ChangeUserPasswordUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.DeleteUserPreferencesUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.DeleteUserUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.LoginUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.LogoutAllSessionsUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.LogoutUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.MergeUserPreferencesUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.RefreshTokenUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.RegisterUserUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.RejectAccessRequestUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.ReplaceUserPreferencesUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.RequestPasswordResetUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.ResendVerificationOtpUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.ResetPasswordUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.SubmitAccessRequestUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.UpdateUserPrivilegesUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.UpdateUserProfileUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.VerifyEmailOtpUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.port.in.CheckUserExistsUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetAccessRequestByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetAuthorizedUserByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetMyAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUserByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUsersByIdsUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.ListAccessRequestsUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.in.ListUsersUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.AccessRequestReadPort;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserPreferenceReadPort;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserReadPort;
import com.uce.brainForge.backEnd.identity.application.query.usecase.CheckUserExistsUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.GetAccessRequestByIdUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.GetAuthorizedUserByIdUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.GetMyAccessRequestUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.GetUserByIdUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.GetUserPreferencesUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.GetUsersByIdsUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.ListAccessRequestsUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.query.usecase.ListUsersUseCaseImpl;
import com.uce.brainForge.backEnd.identity.domain.repository.AccessRequestRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserPreferenceRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdentityConfig {

    // ---- Auth Commands ----

    @Bean
    public RegisterUserUseCase registerUserUseCase(UserRepository userRepository,
                                                   OtpRepository otpRepository,
                                                   PasswordHasher passwordHasher,
                                                   EmailSender emailSender,
                                                   OrganizationReferencePort organizationReferencePort) {
        return new RegisterUserUseCaseImpl(userRepository, otpRepository, passwordHasher, emailSender, organizationReferencePort);
    }

    @Bean
    public LoginUseCase loginUseCase(UserRepository userRepository,
                                     RefreshTokenRepository refreshTokenRepository,
                                     PasswordHasher passwordHasher,
                                     TokenServicePort tokenServicePort) {
        return new LoginUseCaseImpl(userRepository, refreshTokenRepository, passwordHasher, tokenServicePort);
    }

    @Bean
    public RefreshTokenUseCase refreshTokenUseCase(UserRepository userRepository,
                                                   RefreshTokenRepository refreshTokenRepository,
                                                   TokenServicePort tokenServicePort) {
        return new RefreshTokenUseCaseImpl(userRepository, refreshTokenRepository, tokenServicePort);
    }

    @Bean
    public LogoutUseCase logoutUseCase(RefreshTokenRepository refreshTokenRepository, TokenServicePort tokenServicePort) {
        return new LogoutUseCaseImpl(refreshTokenRepository, tokenServicePort);
    }

    @Bean
    public LogoutAllSessionsUseCase logoutAllSessionsUseCase(RefreshTokenRepository refreshTokenRepository) {
        return new LogoutAllSessionsUseCaseImpl(refreshTokenRepository);
    }

    @Bean
    public VerifyEmailOtpUseCase verifyEmailOtpUseCase(UserRepository userRepository,
                                                       OtpRepository otpRepository,
                                                       PasswordHasher passwordHasher) {
        return new VerifyEmailOtpUseCaseImpl(userRepository, otpRepository, passwordHasher);
    }

    @Bean
    public ResendVerificationOtpUseCase resendVerificationOtpUseCase(UserRepository userRepository,
                                                                     OtpRepository otpRepository,
                                                                     PasswordHasher passwordHasher,
                                                                     EmailSender emailSender) {
        return new ResendVerificationOtpUseCaseImpl(userRepository, otpRepository, passwordHasher, emailSender);
    }

    @Bean
    public RequestPasswordResetUseCase requestPasswordResetUseCase(UserRepository userRepository,
                                                                   OtpRepository otpRepository,
                                                                   PasswordHasher passwordHasher,
                                                                   EmailSender emailSender) {
        return new RequestPasswordResetUseCaseImpl(userRepository, otpRepository, passwordHasher, emailSender);
    }

    @Bean
    public ResetPasswordUseCase resetPasswordUseCase(UserRepository userRepository,
                                                     OtpRepository otpRepository,
                                                     RefreshTokenRepository refreshTokenRepository,
                                                     PasswordHasher passwordHasher) {
        return new ResetPasswordUseCaseImpl(userRepository, otpRepository, refreshTokenRepository, passwordHasher);
    }

    // ---- User Commands ----

    @Bean
    public AdminUpdateUserUseCase adminUpdateUserUseCase(UserRepository userRepository,
                                                         RefreshTokenRepository refreshTokenRepository,
                                                         OrganizationReferencePort organizationReferencePort) {
        return new AdminUpdateUserUseCaseImpl(userRepository, refreshTokenRepository, organizationReferencePort);
    }

    @Bean
    public UpdateUserProfileUseCase updateUserProfileUseCase(UserRepository userRepository,
                                                             OrganizationReferencePort organizationReferencePort) {
        return new UpdateUserProfileUseCaseImpl(userRepository, organizationReferencePort);
    }

    @Bean
    public ChangeUserPasswordUseCase changeUserPasswordUseCase(UserRepository userRepository,
                                                               RefreshTokenRepository refreshTokenRepository,
                                                               PasswordHasher passwordHasher) {
        return new ChangeUserPasswordUseCaseImpl(userRepository, refreshTokenRepository, passwordHasher);
    }

    @Bean
    public UpdateUserPrivilegesUseCase updateUserPrivilegesUseCase(UserRepository userRepository,
                                                                   RefreshTokenRepository refreshTokenRepository) {
        return new UpdateUserPrivilegesUseCaseImpl(userRepository, refreshTokenRepository);
    }

    @Bean
    public DeleteUserUseCase deleteUserUseCase(UserRepository userRepository,
                                               RefreshTokenRepository refreshTokenRepository) {
        return new DeleteUserUseCaseImpl(userRepository, refreshTokenRepository);
    }

    // ---- User Preference Commands ----

    @Bean
    public ReplaceUserPreferencesUseCase replaceUserPreferencesUseCase(UserPreferenceRepository userPreferenceRepository,
                                                                       UserRepository userRepository) {
        return new ReplaceUserPreferencesUseCaseImpl(userPreferenceRepository, userRepository);
    }

    @Bean
    public MergeUserPreferencesUseCase mergeUserPreferencesUseCase(UserPreferenceRepository userPreferenceRepository,
                                                                   UserRepository userRepository) {
        return new MergeUserPreferencesUseCaseImpl(userPreferenceRepository, userRepository);
    }

    @Bean
    public DeleteUserPreferencesUseCase deleteUserPreferencesUseCase(UserPreferenceRepository userPreferenceRepository) {
        return new DeleteUserPreferencesUseCaseImpl(userPreferenceRepository);
    }

    // ---- Access Request Commands ----

    @Bean
    public SubmitAccessRequestUseCase submitAccessRequestUseCase(AccessRequestRepository accessRequestRepository,
                                                                 UserRepository userRepository,
                                                                 OrganizationReferencePort organizationReferencePort) {
        return new SubmitAccessRequestUseCaseImpl(accessRequestRepository, userRepository, organizationReferencePort);
    }

    @Bean
    public ApproveAccessRequestUseCase approveAccessRequestUseCase(AccessRequestRepository accessRequestRepository,
                                                                   UserRepository userRepository) {
        return new ApproveAccessRequestUseCaseImpl(accessRequestRepository, userRepository);
    }

    @Bean
    public RejectAccessRequestUseCase rejectAccessRequestUseCase(AccessRequestRepository accessRequestRepository) {
        return new RejectAccessRequestUseCaseImpl(accessRequestRepository);
    }

    // ---- Queries ----

    @Bean
    public GetUserByIdUseCase getUserByIdUseCase(UserReadPort userReadPort) {
        return new GetUserByIdUseCaseImpl(userReadPort);
    }

    @Bean
    public GetAuthorizedUserByIdUseCase getAuthorizedUserByIdUseCase(UserReadPort userReadPort) {
        return new GetAuthorizedUserByIdUseCaseImpl(userReadPort);
    }

    @Bean
    public GetUsersByIdsUseCase getUsersByIdsUseCase(UserReadPort userReadPort) {
        return new GetUsersByIdsUseCaseImpl(userReadPort);
    }

    @Bean
    public CheckUserExistsUseCase checkUserExistsUseCase(UserReadPort userReadPort) {
        return new CheckUserExistsUseCaseImpl(userReadPort);
    }

    @Bean
    public ListUsersUseCase listUsersUseCase(UserReadPort userReadPort) {
        return new ListUsersUseCaseImpl(userReadPort);
    }

    @Bean
    public GetUserPreferencesUseCase getUserPreferencesUseCase(UserPreferenceReadPort userPreferenceReadPort) {
        return new GetUserPreferencesUseCaseImpl(userPreferenceReadPort);
    }

    @Bean
    public GetAccessRequestByIdUseCase getAccessRequestByIdUseCase(AccessRequestReadPort accessRequestReadPort) {
        return new GetAccessRequestByIdUseCaseImpl(accessRequestReadPort);
    }

    @Bean
    public GetMyAccessRequestUseCase getMyAccessRequestUseCase(AccessRequestReadPort accessRequestReadPort) {
        return new GetMyAccessRequestUseCaseImpl(accessRequestReadPort);
    }

    @Bean
    public ListAccessRequestsUseCase listAccessRequestsUseCase(AccessRequestReadPort accessRequestReadPort) {
        return new ListAccessRequestsUseCaseImpl(accessRequestReadPort);
    }
}
