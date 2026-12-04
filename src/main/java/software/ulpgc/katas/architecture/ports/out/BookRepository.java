package software.ulpgc.katas.architecture.ports.out;

import software.ulpgc.katas.architecture.model.Book;

import java.util.List;

public interface BookRepository {
    List<Book> findAll();
    Book findById(int id);
    int nextId();
    Book save(Book book);
    boolean deleteById();
}
