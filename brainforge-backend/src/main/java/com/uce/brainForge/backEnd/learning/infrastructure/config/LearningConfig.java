package com.uce.brainForge.backEnd.learning.infrastructure.config;

import com.uce.brainForge.backEnd.learning.application.command.port.in.AddActivityQuestionUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.CreateActivityUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.CreatePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeleteActivityUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeletePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeleteUserProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.GradeActivityQuestionUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.ImportActivityQuestionsUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.RevokePracticeAccessByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SelectActivityAnswerUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SetStudentPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.StartActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SubmitActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpdateActivityUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpdatePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpsertUserProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.ActivityFileParserPort;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.application.command.usecase.AddActivityQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.CreateActivityUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.CreatePracticeUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.DeleteActivityUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.DeletePracticeUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.DeleteUserProgressUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.GradeActivityQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.ImportActivityQuestionsUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.RevokePracticeAccessByIdUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.SelectActivityAnswerUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.SetStudentPracticeAccessUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.StartActivityAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.SubmitActivityAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.UpdateActivityUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.UpdatePracticeUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.command.usecase.UpsertUserProgressUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.port.in.CheckPracticeEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetActivityAttemptByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetActivityByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetPracticeByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetStudentActivityViewUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivitiesByModuleUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivitiesFilteredUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivityProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListFilteredActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListPracticesByModuleUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.LoadActivityAttemptQuestionsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ReviewActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningAccessCheckReadPort;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import com.uce.brainForge.backEnd.learning.application.query.usecase.CheckPracticeEnabledForStudentUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.GetActivityAttemptByIdUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.GetActivityByIdUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.GetPracticeByIdUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.GetStudentActivityViewUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListActivitiesByModuleUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListActivitiesFilteredUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListActivityAttemptsUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListActivityProgressUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListFilteredActivityAttemptsUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListPracticeAccessUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListPracticesByModuleUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListStudentActivityAttemptsUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListStudentPracticeAccessUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ListStudentProgressUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.LoadActivityAttemptQuestionsUseCaseImpl;
import com.uce.brainForge.backEnd.learning.application.query.usecase.ReviewActivityAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeAccessRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LearningConfig {

    // ---- Activity & Attempt Commands ----

    @Bean
    public CreateActivityUseCase createActivityUseCase(ActivityRepository activityRepository,
                                                       LearningExternalReferencePort externalReferencePort) {
        return new CreateActivityUseCaseImpl(activityRepository, externalReferencePort);
    }

    @Bean
    public UpdateActivityUseCase updateActivityUseCase(ActivityRepository activityRepository) {
        return new UpdateActivityUseCaseImpl(activityRepository);
    }

    @Bean
    public DeleteActivityUseCase deleteActivityUseCase(ActivityRepository activityRepository) {
        return new DeleteActivityUseCaseImpl(activityRepository);
    }

    @Bean
    public AddActivityQuestionUseCase addActivityQuestionUseCase(ActivityRepository activityRepository) {
        return new AddActivityQuestionUseCaseImpl(activityRepository);
    }

    @Bean
    public ImportActivityQuestionsUseCase importActivityQuestionsUseCase(ActivityRepository activityRepository,
                                                                         ActivityFileParserPort fileParserPort) {
        return new ImportActivityQuestionsUseCaseImpl(activityRepository, fileParserPort);
    }

    @Bean
    public SelectActivityAnswerUseCase selectActivityAnswerUseCase(ActivityAttemptRepository attemptRepository,
                                                                   ActivityRepository activityRepository,
                                                                   LearningExternalReferencePort externalReferencePort) {
        return new SelectActivityAnswerUseCaseImpl(attemptRepository, activityRepository, externalReferencePort);
    }

    @Bean
    public GradeActivityQuestionUseCase gradeActivityQuestionUseCase(ActivityAttemptRepository attemptRepository,
                                                                     ActivityRepository activityRepository) {
        return new GradeActivityQuestionUseCaseImpl(attemptRepository, activityRepository);
    }

    @Bean
    public StartActivityAttemptUseCase startActivityAttemptUseCase(ActivityRepository activityRepository,
                                                                   ActivityAttemptRepository activityAttemptRepository,
                                                                   UserProgressRepository userProgressRepository,
                                                                   LearningExternalReferencePort externalReferencePort) {
        return new StartActivityAttemptUseCaseImpl(
                activityRepository, activityAttemptRepository, userProgressRepository, externalReferencePort);
    }

    @Bean
    public SubmitActivityAttemptUseCase submitActivityAttemptUseCase(ActivityRepository activityRepository,
                                                                     ActivityAttemptRepository activityAttemptRepository,
                                                                     UserProgressRepository userProgressRepository,
                                                                     LearningExternalReferencePort externalReferencePort) {
        return new SubmitActivityAttemptUseCaseImpl(
                activityRepository, activityAttemptRepository, userProgressRepository, externalReferencePort);
    }

    // ---- Practice & Access Commands ----

    @Bean
    public CreatePracticeUseCase createPracticeUseCase(PracticeRepository practiceRepository,
                                                       LearningExternalReferencePort externalReferencePort) {
        return new CreatePracticeUseCaseImpl(practiceRepository, externalReferencePort);
    }

    @Bean
    public UpdatePracticeUseCase updatePracticeUseCase(PracticeRepository practiceRepository,
                                                       LearningExternalReferencePort externalReferencePort) {
        return new UpdatePracticeUseCaseImpl(practiceRepository, externalReferencePort);
    }

    @Bean
    public DeletePracticeUseCase deletePracticeUseCase(PracticeRepository practiceRepository) {
        return new DeletePracticeUseCaseImpl(practiceRepository);
    }

    @Bean
    public SetStudentPracticeAccessUseCase setStudentPracticeAccessUseCase(PracticeRepository practiceRepository,
                                                                           PracticeAccessRepository practiceAccessRepository,
                                                                           LearningExternalReferencePort externalReferencePort) {
        return new SetStudentPracticeAccessUseCaseImpl(practiceRepository, practiceAccessRepository, externalReferencePort);
    }

    @Bean
    public RevokePracticeAccessByIdUseCase revokePracticeAccessByIdUseCase(PracticeAccessRepository practiceAccessRepository) {
        return new RevokePracticeAccessByIdUseCaseImpl(practiceAccessRepository);
    }

    // ---- User Progress Commands ----

    @Bean
    public UpsertUserProgressUseCase upsertUserProgressUseCase(UserProgressRepository userProgressRepository,
                                                               ActivityRepository activityRepository) {
        return new UpsertUserProgressUseCaseImpl(userProgressRepository, activityRepository);
    }

    @Bean
    public DeleteUserProgressUseCase deleteUserProgressUseCase(UserProgressRepository userProgressRepository) {
        return new DeleteUserProgressUseCaseImpl(userProgressRepository);
    }

    // ---- Queries ----

    @Bean
    public GetActivityByIdUseCase getActivityByIdUseCase(LearningReadPort learningReadPort) {
        return new GetActivityByIdUseCaseImpl(learningReadPort);
    }

    @Bean
    public GetStudentActivityViewUseCase getStudentActivityViewUseCase(LearningReadPort learningReadPort,
                                                                       LearningAccessCheckReadPort accessCheckReadPort) {
        return new GetStudentActivityViewUseCaseImpl(learningReadPort, accessCheckReadPort);
    }

    @Bean
    public ListActivitiesByModuleUseCase listActivitiesByModuleUseCase(LearningReadPort learningReadPort) {
        return new ListActivitiesByModuleUseCaseImpl(learningReadPort);
    }

    @Bean
    public GetActivityAttemptByIdUseCase getActivityAttemptByIdUseCase(LearningReadPort learningReadPort) {
        return new GetActivityAttemptByIdUseCaseImpl(learningReadPort);
    }

    @Bean
    public ListActivityAttemptsUseCase listActivityAttemptsUseCase(LearningReadPort learningReadPort) {
        return new ListActivityAttemptsUseCaseImpl(learningReadPort);
    }

    @Bean
    public ListStudentActivityAttemptsUseCase listStudentActivityAttemptsUseCase(LearningReadPort learningReadPort) {
        return new ListStudentActivityAttemptsUseCaseImpl(learningReadPort);
    }

    @Bean
    public GetPracticeByIdUseCase getPracticeByIdUseCase(LearningReadPort learningReadPort,
                                                         LearningAccessCheckReadPort accessCheckReadPort) {
        return new GetPracticeByIdUseCaseImpl(learningReadPort, accessCheckReadPort);
    }

    @Bean
    public ListPracticesByModuleUseCase listPracticesByModuleUseCase(LearningReadPort learningReadPort,
                                                                     LearningAccessCheckReadPort accessCheckReadPort) {
        return new ListPracticesByModuleUseCaseImpl(learningReadPort, accessCheckReadPort);
    }

    @Bean
    public ListPracticeAccessUseCase listPracticeAccessUseCase(LearningReadPort learningReadPort) {
        return new ListPracticeAccessUseCaseImpl(learningReadPort);
    }

    @Bean
    public CheckPracticeEnabledForStudentUseCase checkPracticeEnabledForStudentUseCase(LearningReadPort learningReadPort) {
        return new CheckPracticeEnabledForStudentUseCaseImpl(learningReadPort);
    }

    @Bean
    public ListStudentPracticeAccessUseCase listStudentPracticeAccessUseCase(LearningReadPort learningReadPort) {
        return new ListStudentPracticeAccessUseCaseImpl(learningReadPort);
    }

    @Bean
    public ListStudentProgressUseCase listStudentProgressUseCase(LearningReadPort learningReadPort) {
        return new ListStudentProgressUseCaseImpl(learningReadPort);
    }

    @Bean
    public ListActivityProgressUseCase listActivityProgressUseCase(LearningReadPort learningReadPort) {
        return new ListActivityProgressUseCaseImpl(learningReadPort);
    }

    @Bean
    public ListActivitiesFilteredUseCase listActivitiesFilteredUseCase(LearningReadPort learningReadPort) {
        return new ListActivitiesFilteredUseCaseImpl(learningReadPort);
    }

    @Bean
    public ListFilteredActivityAttemptsUseCase listFilteredActivityAttemptsUseCase(LearningReadPort learningReadPort) {
        return new ListFilteredActivityAttemptsUseCaseImpl(learningReadPort);
    }

    @Bean
    public LoadActivityAttemptQuestionsUseCase loadActivityAttemptQuestionsUseCase(
            LearningReadPort learningReadPort,
            LearningAccessCheckReadPort accessCheckReadPort) {
        return new LoadActivityAttemptQuestionsUseCaseImpl(learningReadPort, accessCheckReadPort);
    }

    @Bean
    public ReviewActivityAttemptUseCase reviewActivityAttemptUseCase(LearningReadPort learningReadPort) {
        return new ReviewActivityAttemptUseCaseImpl(learningReadPort);
    }
}
