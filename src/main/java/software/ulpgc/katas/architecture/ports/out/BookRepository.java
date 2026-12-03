package software.ulpgc.katas.architecture.ports.out;

import software.ulpgc.katas.architecture.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll();
    Optional<Book> findById(int id);
    int nextId();
    Book save(Book book);
    boolean deleteById(int id);
}
