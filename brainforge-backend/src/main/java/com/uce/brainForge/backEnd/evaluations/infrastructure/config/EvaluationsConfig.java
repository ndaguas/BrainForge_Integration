package com.uce.brainForge.backEnd.evaluations.infrastructure.config;

import com.uce.brainForge.backEnd.evaluations.application.command.port.in.AddEvaluationAllowedStudentsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.AddEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.CreateEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.CreateEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.GradeEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.GradeEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.ImportEvaluationQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.RemoveEvaluationAllowedStudentUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.SelectEvaluationAnswerUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.StartEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.SubmitEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationFileParserPort;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.AddEvaluationAllowedStudentsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.AddEvaluationQuestionOptionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.CreateEvaluationQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.CreateEvaluationUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.DeleteEvaluationAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.DeleteEvaluationQuestionOptionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.DeleteEvaluationQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.DeleteEvaluationUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.GradeEvaluationAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.GradeEvaluationQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.ImportEvaluationQuestionsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.RemoveEvaluationAllowedStudentUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.SelectEvaluationAnswerUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.StartEvaluationAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.SubmitEvaluationAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.UpdateEvaluationQuestionOptionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.UpdateEvaluationQuestionUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.command.usecase.UpdateEvaluationUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.AccessEvaluationByCodeUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetEvaluationByIdUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetStudentEvaluationSummaryUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.GetStudentEvaluationViewUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationAllowedStudentsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationsByModuleUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationsFilteredUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListFilteredEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListStudentEvaluationAttemptsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListStudentEvaluationsByModuleUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.LoadEvaluationAttemptQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ReviewEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationAccessCheckReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.AccessEvaluationByCodeUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.GetEvaluationByIdUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.GetStudentEvaluationSummaryUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.GetStudentEvaluationViewUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListEvaluationAllowedStudentsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListEvaluationAttemptsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListEvaluationQuestionsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListEvaluationsByModuleUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListEvaluationsFilteredUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListFilteredEvaluationAttemptsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListStudentEvaluationAttemptsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ListStudentEvaluationsByModuleUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.LoadEvaluationAttemptQuestionsUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.application.query.usecase.ReviewEvaluationAttemptUseCaseImpl;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptAnswerRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvaluationsConfig {

    // ---- Evaluation & Allowed Students Commands ----

    @Bean
    public CreateEvaluationUseCase createEvaluationUseCase(EvaluationRepository evaluationRepository,
                                                           EvaluationExternalReferencePort externalReferencePort) {
        return new CreateEvaluationUseCaseImpl(evaluationRepository, externalReferencePort);
    }

    @Bean
    public UpdateEvaluationUseCase updateEvaluationUseCase(EvaluationRepository evaluationRepository) {
        return new UpdateEvaluationUseCaseImpl(evaluationRepository);
    }

    @Bean
    public DeleteEvaluationUseCase deleteEvaluationUseCase(EvaluationRepository evaluationRepository) {
        return new DeleteEvaluationUseCaseImpl(evaluationRepository);
    }

    @Bean
    public ImportEvaluationQuestionsUseCase importEvaluationQuestionsUseCase(EvaluationRepository evaluationRepository,
                                                                             EvaluationQuestionRepository questionRepository,
                                                                             EvaluationQuestionOptionRepository optionRepository,
                                                                             EvaluationFileParserPort fileParserPort) {
        return new ImportEvaluationQuestionsUseCaseImpl(
                evaluationRepository, questionRepository, optionRepository, fileParserPort);
    }

    @Bean
    public AddEvaluationAllowedStudentsUseCase addEvaluationAllowedStudentsUseCase(
            EvaluationRepository evaluationRepository,
            EvaluationAllowedStudentRepository allowedStudentRepository,
            EvaluationExternalReferencePort externalReferencePort) {
        return new AddEvaluationAllowedStudentsUseCaseImpl(
                evaluationRepository, allowedStudentRepository, externalReferencePort);
    }

    @Bean
    public RemoveEvaluationAllowedStudentUseCase removeEvaluationAllowedStudentUseCase(
            EvaluationRepository evaluationRepository,
            EvaluationAllowedStudentRepository allowedStudentRepository) {
        return new RemoveEvaluationAllowedStudentUseCaseImpl(evaluationRepository, allowedStudentRepository);
    }

    // ---- Question & Option Commands ----

    @Bean
    public CreateEvaluationQuestionUseCase createEvaluationQuestionUseCase(
            EvaluationRepository evaluationRepository,
            EvaluationQuestionRepository questionRepository,
            EvaluationQuestionOptionRepository optionRepository) {
        return new CreateEvaluationQuestionUseCaseImpl(evaluationRepository, questionRepository, optionRepository);
    }

    @Bean
    public UpdateEvaluationQuestionUseCase updateEvaluationQuestionUseCase(
            EvaluationQuestionRepository questionRepository) {
        return new UpdateEvaluationQuestionUseCaseImpl(questionRepository);
    }

    @Bean
    public DeleteEvaluationQuestionUseCase deleteEvaluationQuestionUseCase(
            EvaluationQuestionRepository questionRepository) {
        return new DeleteEvaluationQuestionUseCaseImpl(questionRepository);
    }

    @Bean
    public AddEvaluationQuestionOptionUseCase addEvaluationQuestionOptionUseCase(
            EvaluationQuestionRepository questionRepository,
            EvaluationQuestionOptionRepository optionRepository) {
        return new AddEvaluationQuestionOptionUseCaseImpl(questionRepository, optionRepository);
    }

    @Bean
    public UpdateEvaluationQuestionOptionUseCase updateEvaluationQuestionOptionUseCase(
            EvaluationQuestionRepository questionRepository,
            EvaluationQuestionOptionRepository optionRepository) {
        return new UpdateEvaluationQuestionOptionUseCaseImpl(questionRepository, optionRepository);
    }

    @Bean
    public DeleteEvaluationQuestionOptionUseCase deleteEvaluationQuestionOptionUseCase(
            EvaluationQuestionRepository questionRepository,
            EvaluationQuestionOptionRepository optionRepository) {
        return new DeleteEvaluationQuestionOptionUseCaseImpl(questionRepository, optionRepository);
    }

    // ---- Attempt Commands ----

    @Bean
    public StartEvaluationAttemptUseCase startEvaluationAttemptUseCase(
            EvaluationRepository evaluationRepository,
            EvaluationQuestionRepository questionRepository,
            EvaluationQuestionOptionRepository optionRepository,
            EvaluationAllowedStudentRepository allowedStudentRepository,
            EvaluationAttemptRepository attemptRepository,
            EvaluationExternalReferencePort externalReferencePort) {
        return new StartEvaluationAttemptUseCaseImpl(
                evaluationRepository, questionRepository, optionRepository,
                allowedStudentRepository, attemptRepository, externalReferencePort);
    }

    @Bean
    public SubmitEvaluationAttemptUseCase submitEvaluationAttemptUseCase(
            EvaluationRepository evaluationRepository,
            EvaluationQuestionRepository questionRepository,
            EvaluationQuestionOptionRepository optionRepository,
            EvaluationAllowedStudentRepository allowedStudentRepository,
            EvaluationAttemptRepository attemptRepository,
            EvaluationAttemptAnswerRepository attemptAnswerRepository,
            EvaluationExternalReferencePort externalReferencePort) {
        return new SubmitEvaluationAttemptUseCaseImpl(
                evaluationRepository, questionRepository, optionRepository, allowedStudentRepository,
                attemptRepository, attemptAnswerRepository, externalReferencePort);
    }

    @Bean
    public GradeEvaluationAttemptUseCase gradeEvaluationAttemptUseCase(EvaluationAttemptRepository attemptRepository) {
        return new GradeEvaluationAttemptUseCaseImpl(attemptRepository);
    }

    @Bean
    public DeleteEvaluationAttemptUseCase deleteEvaluationAttemptUseCase(EvaluationAttemptRepository attemptRepository) {
        return new DeleteEvaluationAttemptUseCaseImpl(attemptRepository);
    }

    @Bean
    public SelectEvaluationAnswerUseCase selectEvaluationAnswerUseCase(
            EvaluationAttemptRepository attemptRepository,
            EvaluationRepository evaluationRepository,
            EvaluationAllowedStudentRepository allowedStudentRepository,
            EvaluationExternalReferencePort externalReferencePort) {
        return new SelectEvaluationAnswerUseCaseImpl(
                attemptRepository, evaluationRepository, allowedStudentRepository, externalReferencePort);
    }

    @Bean
    public GradeEvaluationQuestionUseCase gradeEvaluationQuestionUseCase(
            EvaluationAttemptRepository attemptRepository,
            EvaluationAttemptAnswerRepository attemptAnswerRepository,
            EvaluationRepository evaluationRepository,
            EvaluationQuestionRepository questionRepository) {
        return new GradeEvaluationQuestionUseCaseImpl(
                attemptRepository, attemptAnswerRepository, evaluationRepository, questionRepository);
    }

    // ---- Queries ----

    @Bean
    public GetEvaluationByIdUseCase getEvaluationByIdUseCase(EvaluationReadPort evaluationReadPort) {
        return new GetEvaluationByIdUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public ListEvaluationsByModuleUseCase listEvaluationsByModuleUseCase(EvaluationReadPort evaluationReadPort) {
        return new ListEvaluationsByModuleUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public GetStudentEvaluationViewUseCase getStudentEvaluationViewUseCase(
            EvaluationReadPort evaluationReadPort,
            EvaluationAccessCheckReadPort accessCheckReadPort) {
        return new GetStudentEvaluationViewUseCaseImpl(evaluationReadPort, accessCheckReadPort);
    }

    @Bean
    public ListStudentEvaluationsByModuleUseCase listStudentEvaluationsByModuleUseCase(
            EvaluationReadPort evaluationReadPort,
            EvaluationAccessCheckReadPort accessCheckReadPort) {
        return new ListStudentEvaluationsByModuleUseCaseImpl(evaluationReadPort, accessCheckReadPort);
    }

    @Bean
    public AccessEvaluationByCodeUseCase accessEvaluationByCodeUseCase(
            EvaluationReadPort evaluationReadPort,
            EvaluationAccessCheckReadPort accessCheckReadPort) {
        return new AccessEvaluationByCodeUseCaseImpl(evaluationReadPort, accessCheckReadPort);
    }

    @Bean
    public ListEvaluationQuestionsUseCase listEvaluationQuestionsUseCase(EvaluationReadPort evaluationReadPort) {
        return new ListEvaluationQuestionsUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public ListEvaluationAllowedStudentsUseCase listEvaluationAllowedStudentsUseCase(EvaluationReadPort evaluationReadPort) {
        return new ListEvaluationAllowedStudentsUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public ListEvaluationAttemptsUseCase listEvaluationAttemptsUseCase(EvaluationReadPort evaluationReadPort) {
        return new ListEvaluationAttemptsUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public ListStudentEvaluationAttemptsUseCase listStudentEvaluationAttemptsUseCase(EvaluationReadPort evaluationReadPort) {
        return new ListStudentEvaluationAttemptsUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public GetStudentEvaluationSummaryUseCase getStudentEvaluationSummaryUseCase(EvaluationReadPort evaluationReadPort) {
        return new GetStudentEvaluationSummaryUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public ReviewEvaluationAttemptUseCase reviewEvaluationAttemptUseCase(EvaluationReadPort evaluationReadPort) {
        return new ReviewEvaluationAttemptUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public ListEvaluationsFilteredUseCase listEvaluationsFilteredUseCase(EvaluationReadPort evaluationReadPort) {
        return new ListEvaluationsFilteredUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public ListFilteredEvaluationAttemptsUseCase listFilteredEvaluationAttemptsUseCase(EvaluationReadPort evaluationReadPort) {
        return new ListFilteredEvaluationAttemptsUseCaseImpl(evaluationReadPort);
    }

    @Bean
    public LoadEvaluationAttemptQuestionsUseCase loadEvaluationAttemptQuestionsUseCase(
            EvaluationReadPort evaluationReadPort,
            EvaluationAccessCheckReadPort accessCheckReadPort) {
        return new LoadEvaluationAttemptQuestionsUseCaseImpl(evaluationReadPort, accessCheckReadPort);
    }
}
