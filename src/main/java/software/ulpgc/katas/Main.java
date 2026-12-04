package software.ulpgc.katas;

import software.ulpgc.katas.architecture.domain.BookUseCase;
import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.out.BookRepository;
import software.ulpgc.katas.infrastructure.adapaters.BookController;
import software.ulpgc.katas.infrastructure.adapaters.InMemoryBookRepository;
import software.ulpgc.katas.infrastructure.adapaters.WebServer;

import java.util.List;

public class Main {
    static void main() {
        BookRepository repository = new InMemoryBookRepository(List.of(
                new Book(1, "Cien años de soledad", "Gabriel García Márquez", 1967),
                new Book(2, "Don Quijote de la Mancha", "Miguel de Cervantes", 1605),
                new Book(3, "La sombra del viento", "Carlos Ruiz Zafón", 2001)
        ));
        new WebServer(new BookController(new BookUseCase(repository))).start(8081);
    }
}
