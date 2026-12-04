package com.walleditor.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class WallAssertions {

    private WallAssertions() {
    }

    /**
     * Проверяет, что валидатор вернул хотя бы одну ошибку для указанного поля.
     */
    static void assertHasError(ValidationResult result, WallField field) {
        assertTrue(hasError(result, field),
                () -> "Expected an error for " + field + ". Actual errors: " + result.getErrors());
    }

    /**
     * Проверяет отсутствие ошибок для указанного поля. Ошибки других полей допустимы.
     */
    static void assertHasNoError(ValidationResult result, WallField field) {
        assertFalse(hasError(result, field),
                () -> "Expected no error for " + field + ". Actual errors: " + result.getErrors());
    }

    /**
     * Возвращает true, если хотя бы одна ошибка относится к указанному полю.
     */
    private static boolean hasError(ValidationResult result, WallField field) {
        return result.getErrors().stream().anyMatch(error -> error.field() == field);
    }
}
