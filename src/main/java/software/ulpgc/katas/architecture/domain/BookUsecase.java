package software.ulpgc.katas.architecture.domain;

import software.ulpgc.katas.architecture.dtos.BookRequest;
import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.in.BookService;
import software.ulpgc.katas.architecture.ports.out.BookRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class BookUsecase implements BookService {
    private final BookRepository repository;
    private final BookValidator validator = new BookValidator();

    public BookUsecase(BookRepository repository) {
        this.repository = repository;
    }


    @Override
    public List<Book> getBooks(String author) {
        if (author == null || author.isBlank()) return repository.findAll();
        return repository.findAll().stream().filter(book -> book.isWrittenBy(author)).toList();
    }

    @Override
    public Book getBook(int id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public Book createBook(BookRequest request) {
        validator.validate(request);
        return repository.save(request.toBook(repository.nextId()));
    }

    @Override
    public Book updateBook(int id, BookRequest request) {
        getBook(id);
        validator.validate(request);
        return repository.save(request.toBook(id));
    }

    @Override
    public void deleteBook(int id) {
        if (!repository.deleteById(id)) throw notFound(id);
    }

    private RuntimeException notFound(int id) {
        return new NoSuchElementException("There is no book with such id: " + id);
    }
}
