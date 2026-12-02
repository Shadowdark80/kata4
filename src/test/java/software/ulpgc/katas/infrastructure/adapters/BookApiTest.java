package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.domain.BookUseCase;
import software.ulpgc.katas.architecture.model.Book;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookApiTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();
    private WebServer server;

    @BeforeEach
    void start() {
        server = new WebServer(new BookController(new BookUseCase(new InMemoryBookRepository(List.of(
                new Book(1, "Cien años de soledad", "Gabriel García Márquez", 1967),
                new Book(2, "Don Quijote de la Mancha", "Miguel de Cervantes", 1605)))))).start(0);
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    @Test
    void get_all_books_returns_200_and_json_list() throws Exception {
        HttpResponse<String> response = send("GET", "/libros", null);
        assertEquals(200, response.statusCode());
        assertJson(response);
        assertEquals(2, gson.fromJson(response.body(), JsonArray.class).size());
    }

    @Test
    void get_books_filtered_by_author_query_param() throws Exception {
        HttpResponse<String> response = send("GET", "/libros?author=cervantes", null);
        JsonArray books = gson.fromJson(response.body(), JsonArray.class);
        assertEquals(1, books.size());
        assertEquals("Don Quijote de la Mancha", books.get(0).getAsJsonObject().get("title").getAsString());
    }

    @Test
    void get_one_book() throws Exception {
        HttpResponse<String> response = send("GET", "/libros/1", null);
        assertEquals(200, response.statusCode());
        assertJson(response);
        assertEquals("Cien años de soledad", object(response).get("title").getAsString());
    }

    @Test
    void get_missing_book_returns_404() throws Exception {
        HttpResponse<String> response = send("GET", "/libros/99", null);
        assertEquals(404, response.statusCode());
        assertJson(response);
        assertEquals("Do not exists a book with this id: 99", object(response).get("message").getAsString());
    }

    @Test
    void non_numeric_id_returns_400() throws Exception {
        HttpResponse<String> response = send("GET", "/libros/abc", null);
        assertEquals(400, response.statusCode());
        assertEquals("El id debe ser un número entero: abc", object(response).get("message").getAsString());
    }

    @Test
    void post_creates_book_with_201_and_is_persisted() throws Exception {
        HttpResponse<String> response = send("POST", "/libros",
                "{\"title\":\"Ficciones\",\"author\":\"Jorge Luis Borges\",\"year\":1944}");
        assertEquals(201, response.statusCode());
        assertJson(response);
        JsonObject created = object(response);
        assertEquals(3, created.get("id").getAsInt());
        assertEquals("Ficciones", created.get("title").getAsString());

        HttpResponse<String> check = send("GET", "/libros/3", null);
        assertEquals(200, check.statusCode());
        assertEquals("Jorge Luis Borges", object(check).get("author").getAsString());
    }

    @Test
    void post_with_invalid_data_returns_400() throws Exception {
        HttpResponse<String> response = send("POST", "/libros", "{\"title\":\"\",\"author\":\"X\",\"year\":2000}");
        assertEquals(400, response.statusCode());
        assertJson(response);
        assertEquals("The title cannot be empty", object(response).get("message").getAsString());
        assertEquals(2, gson.fromJson(send("GET", "/libros", null).body(), JsonArray.class).size());
    }

    @Test
    void post_with_malformed_json_or_empty_body_returns_400() throws Exception {
        assertEquals(400, send("POST", "/libros", "{esto no es json").statusCode());
        assertEquals(400, send("POST", "/libros", "{\"title\":\"T\",\"author\":\"A\",\"year\":\"dos mil\"}").statusCode());
        HttpResponse<String> empty = send("POST", "/libros", "");
        assertEquals(400, empty.statusCode());
        assertEquals("There must be a body for the request", object(empty).get("message").getAsString());
    }

    @Test
    void put_replaces_existing_book() throws Exception {
        HttpResponse<String> response = send("PUT", "/libros/2",
                "{\"title\":\"Novelas ejemplares\",\"author\":\"Miguel de Cervantes\",\"year\":1613}");
        assertEquals(200, response.statusCode());
        assertJson(response);
        assertEquals(1613, object(send("GET", "/libros/2", null)).get("year").getAsInt());
    }

    @Test
    void put_missing_book_returns_404_and_invalid_data_returns_400() throws Exception {
        assertEquals(404, send("PUT", "/libros/99", "{\"title\":\"T\",\"author\":\"A\",\"year\":2000}").statusCode());
        assertEquals(400, send("PUT", "/libros/1", "{\"title\":\"T\",\"author\":\"A\",\"year\":3000}").statusCode());
    }

    @Test
    void delete_removes_book_and_second_delete_returns_404() throws Exception {
        HttpResponse<String> response = send("DELETE", "/libros/1", null);
        assertEquals(204, response.statusCode());
        assertEquals(404, send("GET", "/libros/1", null).statusCode());
        assertEquals(404, send("DELETE", "/libros/1", null).statusCode());
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path))
                .header("Content-Type", "application/json")
                .method(method, publisher)
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private JsonObject object(HttpResponse<String> response) {
        return gson.fromJson(response.body(), JsonObject.class);
    }

    private static void assertJson(HttpResponse<String> response) {
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
    }
}
