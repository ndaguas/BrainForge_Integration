package com.uce.brainForge.backEnd.persistence;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlSchemaEntityContractTest {

    private static final Pattern CREATE_TABLE_PATTERN =
            Pattern.compile("CREATE TABLE\\s+(\\w+)\\s*\\((.*?)\\);", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern CREATE_VIEW_PATTERN =
            Pattern.compile("CREATE OR REPLACE VIEW\\s+(\\w+)\\s+AS\\s+SELECT(.*?)FROM\\s+", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern VARCHAR_LEN_PATTERN = Pattern.compile("VARCHAR\\((\\d+)\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern NUMERIC_PS_PATTERN = Pattern.compile("NUMERIC\\((\\d+),\\s*(\\d+)\\)", Pattern.CASE_INSENSITIVE);

    private record SqlColumnSpec(String name, boolean notNull, Integer varcharLength, Integer precision, Integer scale) {
    }

    @Test
    void allSqlTablesAndViewsMustBeCoveredByDecoupledJpaEntitiesWithExactColumnAndConstraintParity() throws IOException {
        String v1 = Files.readString(Path.of("src/main/resources/db/migration/V1__esquema_inicial.sql"));
        String v4 = Files.readString(Path.of("src/main/resources/db/migration/V4__refresh_tokens.sql"));
        String v5 = Files.readString(Path.of("src/main/resources/db/migration/V5__system_logs_and_notifications_activity.sql"));
        String allSql = v1 + "\n" + v4 + "\n" + v5;

        Map<String, Map<String, SqlColumnSpec>> sqlTables = parseSqlTables(allSql);
        Map<String, Set<String>> sqlViews = parseSqlViews(allSql);

        assertEquals(27, sqlTables.size(), "Expected exactly 27 tables across V1, V4 and V5 migrations");
        assertEquals(2, sqlViews.size(), "Expected exactly 2 views in V1 migration");

        JavaClasses imported = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.uce.brainForge.backEnd");

        Map<String, Class<?>> entityByTable = new LinkedHashMap<>();
        for (JavaClass javaClass : imported) {
            Class<?> reflected = javaClass.reflect();
            if (reflected.isAnnotationPresent(Entity.class)) {
                Table tableAnn = reflected.getAnnotation(Table.class);
                assertNotNull(tableAnn, reflected.getName() + " must declare @Table");
                assertEquals("brainforge", tableAnn.schema(), reflected.getName() + " must use schema='brainforge'");
                assertFalse(entityByTable.containsKey(tableAnn.name()),
                        "Duplicate @Entity mapping for table/view: " + tableAnn.name());
                entityByTable.put(tableAnn.name(), reflected);
            }
        }

        Set<String> expectedDbObjects = new LinkedHashSet<>();
        expectedDbObjects.addAll(sqlTables.keySet());
        expectedDbObjects.addAll(sqlViews.keySet());
        assertEquals(expectedDbObjects, entityByTable.keySet(),
                "JPA entities must match 100% of SQL tables and views");

        // Validate every table's columns, nullability, varchar length, and numeric precision/scale
        for (Map.Entry<String, Map<String, SqlColumnSpec>> entry : sqlTables.entrySet()) {
            String tableName = entry.getKey();
            Map<String, SqlColumnSpec> sqlCols = entry.getValue();
            Class<?> entityClass = entityByTable.get(tableName);
            Map<String, Field> entityCols = extractEntityColumns(entityClass);

            assertEquals(sqlCols.keySet(), entityCols.keySet(),
                    "Column mismatch for table '" + tableName + "' on " + entityClass.getSimpleName());

            for (SqlColumnSpec spec : sqlCols.values()) {
                Field field = entityCols.get(spec.name());
                Column colAnn = field.getAnnotation(Column.class);
                assertNotNull(colAnn);
                if (spec.notNull()) {
                    assertFalse(colAnn.nullable(),
                            entityClass.getSimpleName() + "." + field.getName()
                                    + " (" + tableName + "." + spec.name() + ") must have nullable=false");
                } else {
                    assertTrue(colAnn.nullable(),
                            entityClass.getSimpleName() + "." + field.getName()
                                    + " (" + tableName + "." + spec.name() + ") must have nullable=true");
                }
                if (spec.varcharLength() != null) {
                    assertEquals(spec.varcharLength(), colAnn.length(),
                            "Length mismatch on " + tableName + "." + spec.name());
                }
                if (spec.precision() != null) {
                    assertEquals(spec.precision(), colAnn.precision(),
                            "Precision mismatch on " + tableName + "." + spec.name());
                    assertEquals(spec.scale(), colAnn.scale(),
                            "Scale mismatch on " + tableName + "." + spec.name());
                }
            }
        }

        // Validate views
        for (Map.Entry<String, Set<String>> entry : sqlViews.entrySet()) {
            Class<?> viewEntity = entityByTable.get(entry.getKey());
            assertEquals(entry.getValue(), extractEntityColumns(viewEntity).keySet(),
                    "Column mismatch for view '" + entry.getKey() + "' on " + viewEntity.getSimpleName());
        }

        // Verify JSONB array columns map to List
        assertJsonbColumnIsList(entityByTable.get("activities"), "questions");
        assertJsonbColumnIsList(entityByTable.get("evaluations"), "questions");
        assertJsonbColumnIsList(entityByTable.get("evaluation_attempts"), "question_snapshot");

        // Verify JSONB object columns map to Map
        assertJsonbColumnIsMap(entityByTable.get("user_preferences"), "preferences");
        assertJsonbColumnIsMap(entityByTable.get("notifications"), "metadata");
        assertJsonbColumnIsMap(entityByTable.get("ai_models"), "configuration");
        assertJsonbColumnIsMap(entityByTable.get("ai_models"), "metrics");
        assertJsonbColumnIsMap(entityByTable.get("practices"), "content");
        assertJsonbColumnIsMap(entityByTable.get("evaluation_questions"), "metadata");
        assertJsonbColumnIsMap(entityByTable.get("activities_attempts"), "progress_data");
        assertJsonbColumnIsMap(entityByTable.get("evaluation_attempts"), "answers");
        assertJsonbColumnIsMap(entityByTable.get("system_logs"), "details");
    }

    private void assertJsonbColumnIsList(Class<?> entityClass, String columnName) {
        Field field = extractEntityColumns(entityClass).get(columnName);
        assertNotNull(field, "Missing field for " + columnName);
        assertTrue(List.class.isAssignableFrom(field.getType()),
                entityClass.getSimpleName() + "." + field.getName() + " must be List");
    }

    private void assertJsonbColumnIsMap(Class<?> entityClass, String columnName) {
        Field field = extractEntityColumns(entityClass).get(columnName);
        assertNotNull(field, "Missing field for " + columnName);
        assertTrue(Map.class.isAssignableFrom(field.getType()),
                entityClass.getSimpleName() + "." + field.getName() + " must be Map");
    }

    private Map<String, Field> extractEntityColumns(Class<?> entityClass) {
        Map<String, Field> columns = new LinkedHashMap<>();
        for (Field field : entityClass.getDeclaredFields()) {
            if (field.isAnnotationPresent(EmbeddedId.class)) {
                for (Field idField : field.getType().getDeclaredFields()) {
                    Column col = idField.getAnnotation(Column.class);
                    if (col != null) {
                        columns.put(col.name(), idField);
                    }
                }
            } else {
                Column col = field.getAnnotation(Column.class);
                if (col != null) {
                    columns.put(col.name(), field);
                }
            }
        }
        return columns;
    }

    private Map<String, Map<String, SqlColumnSpec>> parseSqlTables(String sql) {
        Map<String, Map<String, SqlColumnSpec>> tables = new LinkedHashMap<>();
        Matcher matcher = CREATE_TABLE_PATTERN.matcher(sql);
        while (matcher.find()) {
            String tableName = matcher.group(1).trim();
            String body = matcher.group(2);
            Map<String, SqlColumnSpec> cols = new LinkedHashMap<>();
            for (String line : body.split("\\r?\\n")) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                String upper = trimmed.toUpperCase(Locale.ROOT);
                if (upper.startsWith("CONSTRAINT ") || upper.startsWith("PRIMARY KEY")
                        || upper.startsWith("FOREIGN KEY") || upper.startsWith("UNIQUE")
                        || upper.startsWith("CHECK") || upper.startsWith("ON UPDATE")
                        || upper.startsWith("REFERENCES")) {
                    continue;
                }
                String[] parts = trimmed.split("\\s+");
                if (parts.length >= 2 && parts[0].matches("[a-z_][a-z0-9_]*")) {
                    String colName = parts[0];
                    boolean notNull = upper.contains("NOT NULL") || upper.contains("PRIMARY KEY");
                    Integer varcharLen = null;
                    Matcher vMatcher = VARCHAR_LEN_PATTERN.matcher(trimmed);
                    if (vMatcher.find()) {
                        varcharLen = Integer.parseInt(vMatcher.group(1));
                    }
                    Integer precision = null;
                    Integer scale = null;
                    Matcher nMatcher = NUMERIC_PS_PATTERN.matcher(trimmed);
                    if (nMatcher.find()) {
                        precision = Integer.parseInt(nMatcher.group(1));
                        scale = Integer.parseInt(nMatcher.group(2));
                    }
                    cols.put(colName, new SqlColumnSpec(colName, notNull, varcharLen, precision, scale));
                }
            }
            tables.put(tableName, cols);
        }
        return tables;
    }

    private Map<String, Set<String>> parseSqlViews(String sql) {
        Map<String, Set<String>> views = new LinkedHashMap<>();
        Matcher matcher = CREATE_VIEW_PATTERN.matcher(sql);
        while (matcher.find()) {
            String viewName = matcher.group(1).trim();
            String selectBlock = matcher.group(2);
            Set<String> cols = new LinkedHashSet<>();
            int depth = 0;
            StringBuilder current = new StringBuilder();
            for (int i = 0; i < selectBlock.length(); i++) {
                char c = selectBlock.charAt(i);
                if (c == '(') {
                    depth++;
                } else if (c == ')') {
                    depth--;
                }
                if (c == ',' && depth == 0) {
                    addViewColumn(cols, current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
            addViewColumn(cols, current.toString());
            views.put(viewName, cols);
        }
        return views;
    }

    private void addViewColumn(Set<String> cols, String expr) {
        String trimmed = expr.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        Matcher asMatcher = Pattern.compile("(?i)\\bAS\\s+(\\w+)\\s*$").matcher(trimmed);
        if (asMatcher.find()) {
            cols.add(asMatcher.group(1).trim());
            return;
        }
        String lastToken = trimmed.contains(".") ? trimmed.substring(trimmed.lastIndexOf('.') + 1) : trimmed;
        cols.add(lastToken.trim());
    }
}
