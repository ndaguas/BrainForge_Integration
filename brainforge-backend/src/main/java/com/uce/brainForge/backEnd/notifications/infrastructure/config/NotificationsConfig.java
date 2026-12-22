package com.uce.brainForge.backEnd.notifications.infrastructure.config;

import com.uce.brainForge.backEnd.notifications.application.command.port.in.ConfigureNotificationSettingsUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.DeleteNotificationUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.MarkAllNotificationsAsReadUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.MarkNotificationAsReadUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.SendNotificationUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.out.NotificationSettingsCommandPort;
import com.uce.brainForge.backEnd.notifications.application.command.usecase.ConfigureNotificationSettingsUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.command.usecase.DeleteNotificationUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.command.usecase.MarkAllNotificationsAsReadUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.command.usecase.MarkNotificationAsReadUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.command.usecase.SendNotificationUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.CountUnreadNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.GetLatestNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.GetNotificationSettingsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ListUserNotificationsByTypeUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ListUserNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ReviewNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationReadPort;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationSettingsReadPort;
import com.uce.brainForge.backEnd.notifications.application.query.usecase.CountUnreadNotificationsUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.query.usecase.GetLatestNotificationsUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.query.usecase.GetNotificationSettingsUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.query.usecase.ListUserNotificationsByTypeUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.query.usecase.ListUserNotificationsUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.application.query.usecase.ReviewNotificationsUseCaseImpl;
import com.uce.brainForge.backEnd.notifications.domain.repository.NotificationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationsConfig {

    @Bean
    public SendNotificationUseCase sendNotificationUseCase(NotificationRepository notificationRepository) {
        return new SendNotificationUseCaseImpl(notificationRepository);
    }

    @Bean
    public MarkNotificationAsReadUseCase markNotificationAsReadUseCase(NotificationRepository notificationRepository) {
        return new MarkNotificationAsReadUseCaseImpl(notificationRepository);
    }

    @Bean
    public MarkAllNotificationsAsReadUseCase markAllNotificationsAsReadUseCase(NotificationRepository notificationRepository) {
        return new MarkAllNotificationsAsReadUseCaseImpl(notificationRepository);
    }

    @Bean
    public DeleteNotificationUseCase deleteNotificationUseCase(NotificationRepository notificationRepository) {
        return new DeleteNotificationUseCaseImpl(notificationRepository);
    }

    @Bean
    public ConfigureNotificationSettingsUseCase configureNotificationSettingsUseCase(
            NotificationSettingsCommandPort settingsCommandPort) {
        return new ConfigureNotificationSettingsUseCaseImpl(settingsCommandPort);
    }

    @Bean
    public ListUserNotificationsUseCase listUserNotificationsUseCase(NotificationReadPort notificationReadPort) {
        return new ListUserNotificationsUseCaseImpl(notificationReadPort);
    }

    @Bean
    public ListUserNotificationsByTypeUseCase listUserNotificationsByTypeUseCase(NotificationReadPort notificationReadPort) {
        return new ListUserNotificationsByTypeUseCaseImpl(notificationReadPort);
    }

    @Bean
    public GetLatestNotificationsUseCase getLatestNotificationsUseCase(NotificationReadPort notificationReadPort) {
        return new GetLatestNotificationsUseCaseImpl(notificationReadPort);
    }

    @Bean
    public ReviewNotificationsUseCase reviewNotificationsUseCase(NotificationReadPort notificationReadPort) {
        return new ReviewNotificationsUseCaseImpl(notificationReadPort);
    }

    @Bean
    public GetNotificationSettingsUseCase getNotificationSettingsUseCase(NotificationSettingsReadPort settingsReadPort) {
        return new GetNotificationSettingsUseCaseImpl(settingsReadPort);
    }

    @Bean
    public CountUnreadNotificationsUseCase countUnreadNotificationsUseCase(NotificationReadPort notificationReadPort) {
        return new CountUnreadNotificationsUseCaseImpl(notificationReadPort);
    }
}
