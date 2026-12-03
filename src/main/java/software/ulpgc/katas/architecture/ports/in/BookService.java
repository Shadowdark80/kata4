package software.ulpgc.katas.architecture.ports.in;

import software.ulpgc.katas.architecture.dtos.BookRequest;
import software.ulpgc.katas.architecture.model.Book;

import java.util.List;

public interface BookService {
    List<Book> getBooks(String author);
    Book getBook(int id);
    Book createBook(BookRequest request);
    Book updateBook(int id, BookRequest request);
    void deleteBook(int id);
}
