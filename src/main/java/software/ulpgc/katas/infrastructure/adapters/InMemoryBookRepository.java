package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.out.BookRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;

public class InMemoryBookRepository implements BookRepository {
    private final Map<Integer, Book> books = new ConcurrentSkipListMap<>();

    public InMemoryBookRepository(List<Book> initialBooks) {
        initialBooks.forEach(this::save);
    }

    @Override
    public List<Book> findAll() {
        return List.copyOf(books.values());
    }

    @Override
    public Optional<Book> findById(int id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public synchronized int nextId() {
        return books.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    @Override
    public Book save(Book book) {
        books.put(book.id(), book);
        return book;
    }

    @Override
    public boolean deleteById(int id) {
        return books.remove(id) != null;
    }
}
