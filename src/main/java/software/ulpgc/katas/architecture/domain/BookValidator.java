package software.ulpgc.katas.architecture.domain;

import software.ulpgc.katas.architecture.dtos.BookRequest;

import java.time.Year;

public class BookValidator {
    public static final int MIN_YEAR = 1450;

    public void validate(BookRequest request) {
        check(request != null, "There must be a body for the request");
        check(hasText(request.title()), "The title cannot be empty");
        check(hasText(request.author()), "The author cannot be empty");
        check(request.year() != null, "The year cannot be empty");
        validateYear(request.year());
    }

    private void validateYear(Integer year) {
        int currentYear = Year.now().getValue();
        check(year >= MIN_YEAR && year <= currentYear, "The year must be between " + MIN_YEAR + " and " + currentYear);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
