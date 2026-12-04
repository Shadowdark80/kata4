package software.ulpgc.katas.architecture.domain;

import software.ulpgc.katas.architecture.dtos.BookRequest;

import java.time.Year;

public class BookValidator {
    private static final int MIN_YEAR = 1450;

    public void validator(BookRequest request){
        check(request != null, "The request body is obligatory");
        check(hasText(request.title()), "The title is obligatory");
        check(hasText(request.author()), "The author is obligatory");
        check(request.year() != null, "The year is obligatory");
        validateYear(request.year());
    }

    private void validateYear(Integer year) {
        int currentYear = Year.now().getValue();
        check(currentYear >= year && year >= MIN_YEAR, "The year must be between " + MIN_YEAR + " and " + currentYear);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public void check(boolean condition, String message){
        if (!condition) throw new IllegalArgumentException(message);
    }
}
