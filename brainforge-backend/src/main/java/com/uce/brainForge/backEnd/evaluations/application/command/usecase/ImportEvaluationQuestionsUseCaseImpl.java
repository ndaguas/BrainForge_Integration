package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.ParsedEvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.ParsedQuestionOption;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.ImportEvaluationQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationFileParserPort;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ImportEvaluationQuestionsUseCaseImpl implements ImportEvaluationQuestionsUseCase {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationQuestionRepository questionRepository;
    private final EvaluationQuestionOptionRepository optionRepository;
    private final EvaluationFileParserPort fileParserPort;

    public ImportEvaluationQuestionsUseCaseImpl(EvaluationRepository evaluationRepository,
                                                EvaluationQuestionRepository questionRepository,
                                                EvaluationQuestionOptionRepository optionRepository,
                                                EvaluationFileParserPort fileParserPort) {
        this.evaluationRepository = evaluationRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.fileParserPort = fileParserPort;
    }

    @Override
    @Transactional
    public Evaluation execute(UUID evaluationId, InputStream content, String filename) {
        Evaluation existing = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_NOT_FOUND",
                        "Evaluation not found: " + evaluationId));
        List<ParsedEvaluationQuestion> parsed = fileParserPort.parse(content, filename);
        if (parsed.isEmpty()) {
            throw new BusinessRuleException("EMPTY_QUESTIONS_FILE", "Imported file does not contain any questions");
        }

        List<Map<String, Object>> jsonQuestions = new ArrayList<>(parsed.size());
        for (int i = 0; i < parsed.size(); i++) {
            ParsedEvaluationQuestion pq = parsed.get(i);
            Map<String, Object> qMap = new LinkedHashMap<>();
            qMap.put("questionKey", pq.questionKey() != null ? pq.questionKey() : "q_" + (i + 1));
            qMap.put("prompt", pq.prompt());
            qMap.put("points", pq.points());
            List<Map<String, Object>> optMaps = new ArrayList<>();
            if (pq.options() != null) {
                for (int j = 0; j < pq.options().size(); j++) {
                    ParsedQuestionOption opt = pq.options().get(j);
                    Map<String, Object> om = new LinkedHashMap<>();
                    om.put("optionKey", opt.optionKey());
                    om.put("optionText", opt.optionText());
                    om.put("isCorrect", opt.correct());
                    om.put("orderIndex", j);
                    optMaps.add(om);
                }
            }
            qMap.put("options", optMaps);
            if (pq.metadata() != null && !pq.metadata().isEmpty()) {
                qMap.put("metadata", pq.metadata());
            }
            jsonQuestions.add(qMap);
        }

        Evaluation updated = evaluationRepository.save(existing.replaceQuestions(jsonQuestions));
        int newRevision = updated.getRevision();

        for (int i = 0; i < parsed.size(); i++) {
            ParsedEvaluationQuestion pq = parsed.get(i);
            String key = pq.questionKey() != null ? pq.questionKey() : "q_" + (i + 1);
            EvaluationQuestion savedQuestion = questionRepository.save(EvaluationQuestion.createNew(
                    updated.getId(), newRevision, key, pq.prompt(), pq.points(), i, pq.metadata()
            ));
            if (pq.options() != null && !pq.options().isEmpty()) {
                List<EvaluationQuestionOption> options = new ArrayList<>(pq.options().size());
                for (int j = 0; j < pq.options().size(); j++) {
                    ParsedQuestionOption opt = pq.options().get(j);
                    options.add(EvaluationQuestionOption.createNew(
                            savedQuestion.getId(), opt.optionKey(), opt.optionText(), opt.correct(), j
                    ));
                }
                optionRepository.saveAll(options);
            }
        }
        return updated;
    }
}
