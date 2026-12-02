package software.ulpgc.katas.architecture.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.dtos.BookRequest;
import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.out.BookRepository;

import java.time.Year;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class BookUseCaseTest {
    private final Map<Integer, Book> books = new TreeMap<>();
    private BookUseCase useCase;

    @BeforeEach
    void setUp() {
        books.put(1, new Book(1, "Cien años de soledad", "Gabriel García Márquez", 1967));
        books.put(2, new Book(2, "Don Quijote de la Mancha", "Miguel de Cervantes", 1605));
        useCase = new BookUseCase(new BookRepository() {
            public List<Book> findAll() { return new ArrayList<>(books.values()); }
            public Optional<Book> findById(int id) { return Optional.ofNullable(books.get(id)); }
            public int nextId() { return books.size() + 1; }
            public Book save(Book book) { books.put(book.id(), book); return book; }
            public boolean deleteById(int id) { return books.remove(id) != null; }
        });
    }

    @Test
    void lists_and_filters_by_author() {
        assertEquals(2, useCase.getBooks(null).size());
        assertEquals(2, useCase.getBooks(" ").size());
        assertEquals(List.of(books.get(2)), useCase.getBooks("CERVANTES"));
    }

    @Test
    void gets_book_or_fails_if_missing() {
        assertEquals("Cien años de soledad", useCase.getBook(1).title());
        assertThrows(NoSuchElementException.class, () -> useCase.getBook(99));
    }

    @Test
    void creates_book_with_trimmed_fields() {
        assertEquals(new Book(3, "Ficciones", "Borges", 1944), useCase.createBook(new BookRequest(" Ficciones ", "Borges ", 1944)));
        assertEquals(3, books.size());
    }

    @Test
    void rejects_invalid_data() {
        int nextYear = Year.now().getValue() + 1;
        for (BookRequest request : Arrays.asList(null, new BookRequest(" ", "A", 2000), new BookRequest("T", null, 2000),
                new BookRequest("T", "A", null), new BookRequest("T", "A", 1449), new BookRequest("T", "A", nextYear)))
            assertThrows(IllegalArgumentException.class, () -> useCase.createBook(request));
        assertEquals(2, books.size());
        assertDoesNotThrow(() -> useCase.createBook(new BookRequest("T", "A", BookValidator.MIN_YEAR)));
        assertDoesNotThrow(() -> useCase.createBook(new BookRequest("T", "A", nextYear - 1)));
    }

    @Test
    void updates_existing_book_only() {
        assertEquals(1985, useCase.updateBook(1, new BookRequest("El amor en los tiempos del cólera", "García Márquez", 1985)).year());
        assertEquals(1985, books.get(1).year());
        assertThrows(NoSuchElementException.class, () -> useCase.updateBook(99, new BookRequest("T", "A", 2000)));
        assertThrows(IllegalArgumentException.class, () -> useCase.updateBook(1, new BookRequest("", "A", 2000)));
    }

    @Test
    void deletes_existing_book_only() {
        useCase.deleteBook(1);
        assertFalse(books.containsKey(1));
        assertThrows(NoSuchElementException.class, () -> useCase.deleteBook(1));
    }
}
