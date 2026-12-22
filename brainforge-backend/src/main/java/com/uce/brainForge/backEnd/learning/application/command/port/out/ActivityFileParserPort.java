package com.uce.brainForge.backEnd.learning.application.command.port.out;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface ActivityFileParserPort {
    List<Map<String, Object>> parseQuestions(InputStream content, String filename);
}
