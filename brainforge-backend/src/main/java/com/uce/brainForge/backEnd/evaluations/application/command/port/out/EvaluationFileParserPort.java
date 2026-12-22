package com.uce.brainForge.backEnd.evaluations.application.command.port.out;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.ParsedEvaluationQuestion;

import java.io.InputStream;
import java.util.List;

public interface EvaluationFileParserPort {
    List<ParsedEvaluationQuestion> parse(InputStream inputStream, String filename);
}
