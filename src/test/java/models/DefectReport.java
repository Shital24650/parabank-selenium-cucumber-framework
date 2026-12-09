package models;

import java.util.List;
import java.util.Objects;

/** Immutable defect record; all example content must be synthetic. */
public record DefectReport(
        String id,
        String title,
        List<String> reproductionSteps,
        String expectedResult,
        String actualResult,
        String environment,
        String evidenceReference) {

    public DefectReport {
        requireText(id, "defect id");
        requireText(title, "title");
        Objects.requireNonNull(reproductionSteps, "reproduction steps must not be null");
        reproductionSteps = List.copyOf(reproductionSteps);
        if (reproductionSteps.isEmpty() || reproductionSteps.stream().anyMatch(
                step -> step == null || step.isBlank())) {
            throw new IllegalArgumentException("reproduction steps must contain non-blank steps");
        }
        requireText(expectedResult, "expected result");
        requireText(actualResult, "actual result");
        requireText(environment, "environment");
        requireText(evidenceReference, "evidence reference");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
