package com.uce.brainForge.backEnd.courses.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CourseStudent {

    private final UUID courseId;
    private final UUID studentId;
    private final String enrollmentNumber;
    private final boolean accessEnabled;
    private final OffsetDateTime enrolledAt;

    public static CourseStudent enroll(UUID courseId, UUID studentId) {
        if (courseId == null || studentId == null) {
            throw new BusinessRuleException("INVALID_ENROLLMENT", "courseId and studentId are required");
        }
        return CourseStudent.builder()
                .courseId(courseId)
                .studentId(studentId)
                .enrollmentNumber("BF-" + UUID.randomUUID())
                .accessEnabled(true)
                .enrolledAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public CourseStudent changeAccess(boolean accessEnabled) {
        return this.toBuilder()
                .accessEnabled(accessEnabled)
                .build();
    }
}
