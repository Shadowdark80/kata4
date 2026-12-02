package software.ulpgc.katas.infrastructure.adapters;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.jetbrains.annotations.NotNull;
import software.ulpgc.katas.architecture.dtos.BookRequest;
import software.ulpgc.katas.architecture.ports.in.BookService;
import static software.ulpgc.katas.infrastructure.adapters.JsonHttp.*;

public class BookController {
    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    public void register(RoutesConfig routes){
        routes.get("/libros", ctx -> send(ctx, HttpStatus.OK, service.getBooks(ctx.queryParam("author"))));
        routes.get("/libros/{id}", ctx -> send(ctx, HttpStatus.OK, service.getBook(id(ctx))));
        routes.post("/libros", ctx -> send(ctx, HttpStatus.CREATED, service.createBook(book(ctx))));
        routes.put("/libros/{id}", ctx -> send(ctx, HttpStatus.OK, service.updateBook(id(ctx), book(ctx))));
        routes.delete("/libros/{id}", this::delete)
    }

    private void delete(Context ctx) {
        service.deleteBook(id(ctx));
        ctx.status(HttpStatus.NO_CONTENT);
    }

    private static BookRequest book(Context ctx) {
        return body(ctx, BookRequest.class);
    }

    private static int id(Context ctx) {
        return intPathParam(ctx, "id");
    }
}
