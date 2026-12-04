# Kata 4 – Book catalogue web service with Javalin

## 1. Goal

This kata exposes the operations of a small **book catalogue** as an HTTP/JSON web service using **Javalin** and **Gson**.

The main learning goals are:

- Start a Javalin server and register each route with the right HTTP method.
- Define an HTTP contract with examples of successful and invalid requests.
- Apply **hexagonal architecture (ports and adapters)**. The domain logic, the HTTP input and the JSON conversion are kept separate, so the model and the use cases do not depend on Javalin or Gson.
- Test the logic of an operation independently from the server.

The Javalin handler works as an **input adapter**. It reads the request data, delegates to the use case and builds the HTTP response.

## 2. Requirements and dependencies

| Item | Version | Purpose |
|---|---|---|
| JDK | 27 (25 or later required by `static void main()`) | Compile and run |
| Maven | 3.x | Build tool |
| `io.javalin:javalin` | 7.3.0 | HTTP server and routing |
| `com.google.code.gson:gson` | 2.13.1 | JSON ⇄ Java objects |
| `org.slf4j:slf4j-simple` | 2.0.17 | Javalin logging |
| `org.junit.jupiter:junit-jupiter` | 5.12.2 | Automated tests (`test` scope) |

## 3. How to build and run

```bash
git clone https://github.com/Shadowdark80/kata4.git
cd kata4
mvn clean package      # compiles the project and runs the 17 tests
mvn exec:java          # starts the server at http://localhost:8081
```

You can also open the project in **IntelliJ IDEA**, reload Maven and run `software.ulpgc.katas.Main`.

When the console shows `Listening on http://localhost:8081/`, open <http://localhost:8081/libros> in a browser to check that it works.

## 4. Project structure and main classes

```
src/main/java/software/ulpgc/katas
├── Main.java                                  # Composition root: wires repository, use case, controller and server (port 8081)
├── architecture                               # Business rules: plain Java only, knows nothing about infrastructure
│   ├── model/Book.java                        # Book record (id, title, author, year) + isWrittenBy(author)
│   ├── dtos/BookRequest.java                  # JSON input of POST/PUT (title, author, year) + toBook(id)
│   ├── ports/in/BookService.java              # Input port: operations offered by the domain
│   ├── ports/out/BookRepository.java          # Output port: storage the domain needs
│   ├── domain/BookUseCase.java                # Use cases: list, get, create, update, delete (implements BookService)
│   └── domain/BookValidator.java              # Validation rules for a book
└── infrastructure/adapaters                   # Connection with the outside world, uses architecture
    ├── WebServer.java                         # Creates, starts and stops Javalin
    ├── BookController.java                    # HTTP routes that delegate to BookService
    ├── ErrorHandler.java                      # Maps exceptions to 400 / 404 JSON responses
    ├── JsonHttp.java                          # Gson helpers: read the request body, write JSON responses
    └── InMemoryBookRepository.java            # In-memory storage (implements BookRepository)
```

**Dependency rule:** `infrastructure` depends on `architecture`, never the other way round. The `architecture` package only imports standard Java classes.

**Validation rules** (`BookValidator`):

- The body, `title` and `author` are required and cannot be blank.
- `year` is required and must be between 1450 and the current year.

**Error handling.** Standard Java exceptions are used, with no custom classes:

| Exception | HTTP status |
|---|---|
| `IllegalArgumentException` (invalid data or non-numeric id) | 400 Bad Request |
| `com.google.gson.JsonParseException` (malformed JSON) | 400 Bad Request |
| `NoSuchElementException` (book not found) | 404 Not Found |

Data is kept **in memory** while the server is running. When the server starts, three sample books are loaded: ids 1, 2 and 3.

## 5. HTTP contract

- **Base URL:** `http://localhost:8081`
- **Content type:** every response with a body is `application/json`.
- **Error body:** `{"status": <code>, "message": "<text>"}`

| Method | Route | Input | Success | Errors |
|---|---|---|---|---|
| `GET` | `/libros` | Optional query param `author` (case-insensitive, partial match) | `200` + list of books | — |
| `GET` | `/libros/{id}` | Path param `id` (integer) | `200` + book | `400` non-numeric id · `404` not found |
| `POST` | `/libros` | JSON body `{"title", "author", "year"}` | `201` + created book | `400` invalid data, empty body or malformed JSON |
| `PUT` | `/libros/{id}` | Path param `id` + JSON body `{"title", "author", "year"}` | `200` + replaced book | `400` invalid data · `404` not found |
| `DELETE` | `/libros/{id}` | Path param `id` | `204` without body | `400` non-numeric id · `404` not found |

Request body example:

```json
{ "title": "Ficciones", "author": "Jorge Luis Borges", "year": 1944 }
```

## 6. Reproducible examples

These are the real responses from a server that has just started, run in this order.

> On Windows PowerShell, use `curl.exe` instead of `curl` and escape the quotes inside the JSON, e.g. `-d '{\"title\":\"Ficciones\",\"author\":\"Borges\",\"year\":1944}'`.

### Valid requests

```bash
curl -i http://localhost:8081/libros
# HTTP/1.1 200 OK
# [{"id":1,"title":"Cien años de soledad","author":"Gabriel García Márquez","year":1967},{"id":2,"title":"Don Quijote de la Mancha","author":"Miguel de Cervantes","year":1605},{"id":3,"title":"La sombra del viento","author":"Carlos Ruiz Zafón","year":2001}]

curl -i "http://localhost:8081/libros?author=Miguel"
# HTTP/1.1 200 OK
# [{"id":2,"title":"Don Quijote de la Mancha","author":"Miguel de Cervantes","year":1605}]

curl -i http://localhost:8081/libros/1
# HTTP/1.1 200 OK
# {"id":1,"title":"Cien años de soledad","author":"Gabriel García Márquez","year":1967}

curl -i -X POST http://localhost:8081/libros -H "Content-Type: application/json" \
     -d '{"title":"Ficciones","author":"Jorge Luis Borges","year":1944}'
# HTTP/1.1 201 Created
# {"id":4,"title":"Ficciones","author":"Jorge Luis Borges","year":1944}

curl -i http://localhost:8081/libros/4            # the created book is stored
# HTTP/1.1 200 OK
# {"id":4,"title":"Ficciones","author":"Jorge Luis Borges","year":1944}

curl -i -X PUT http://localhost:8081/libros/2 -H "Content-Type: application/json" \
     -d '{"title":"Novelas ejemplares","author":"Miguel de Cervantes","year":1613}'
# HTTP/1.1 200 OK
# {"id":2,"title":"Novelas ejemplares","author":"Miguel de Cervantes","year":1613}

curl -i -X DELETE http://localhost:8081/libros/3
# HTTP/1.1 204 No Content

curl -i http://localhost:8081/libros              # shows the update, the creation and the deletion
# HTTP/1.1 200 OK
# [{"id":1,"title":"Cien años de soledad","author":"Gabriel García Márquez","year":1967},{"id":2,"title":"Novelas ejemplares","author":"Miguel de Cervantes","year":1613},{"id":4,"title":"Ficciones","author":"Jorge Luis Borges","year":1944}]
```

### Invalid requests

```bash
curl -i http://localhost:8081/libros/99
# HTTP/1.1 404 Not Found
# {"status":404,"message":"There is no book with id 99"}

curl -i http://localhost:8081/libros/abc
# HTTP/1.1 400 Bad Request
# {"status":400,"message":"The id must be an integer: abc"}

curl -i -X POST http://localhost:8081/libros -H "Content-Type: application/json" \
     -d '{"title":"","author":"Borges","year":1944}'
# HTTP/1.1 400 Bad Request
# {"status":400,"message":"The title is obligatory"}

curl -i -X POST http://localhost:8081/libros -H "Content-Type: application/json" \
     -d '{"title":"Ficciones","author":"Borges","year":3000}'
# HTTP/1.1 400 Bad Request
# {"status":400,"message":"The year must be between 1450 and 2026"}

curl -i -X POST http://localhost:8081/libros -H "Content-Type: application/json" -d '{bad json'
# HTTP/1.1 400 Bad Request
# {"status":400,"message":"The request body do not is a valid JSON book"}

curl -i -X POST http://localhost:8081/libros -H "Content-Type: application/json"
# HTTP/1.1 400 Bad Request
# {"status":400,"message":"The request body is obligatory"}

curl -i -X PUT http://localhost:8081/libros/99 -H "Content-Type: application/json" \
     -d '{"title":"X","author":"Y","year":2000}'
# HTTP/1.1 404 Not Found
# {"status":404,"message":"There is no book with id 99"}

curl -i -X DELETE http://localhost:8081/libros/3  # already deleted
# HTTP/1.1 404 Not Found
# {"status":404,"message":"There is no book with id 3"}
```

## 7. Explanatory video

Video (max. 7 minutes): **[link to the video](https://ADD-VIDEO-LINK-HERE)**

## 8. Kata repetitions

The kata was rebuilt from scratch **three times** with the same domain, the same operations and the same separation of responsibilities. Each repetition is in its own branch, with one commit per class or interface, so the process can be followed in the history.

| Repetition | Branch | Small variation introduced |
|---|---|---|
| 1 | `develop1` | First version: validation messages in Spanish and author filter with `?autor=` |
| 2 | `develop2` | Validation and error messages translated into English, and filter renamed to `?author=` |
| 3 | `develop3` | New wording of the validation messages (`"... is obligatory"`) |
| Final | `master` | Final, evaluable version (same as `develop3`) |

## 9. Verification

**Automated tests** (`mvn test`), available in every branch (`develop1`, `develop2`, `develop3` and `master`). All 17 tests pass:

- `BookUseCaseTest` (6 tests) tests the use case **without the server**, using a fake repository. It covers listing and filtering by author, getting a book, creating, validations including boundary years, updating and deleting, and not-found errors.
- `BookApiTest` (11 tests) starts Javalin on a free port and sends real HTTP requests with `java.net.http.HttpClient`. It checks the status code, the `application/json` content type, the JSON body, the 400/404 errors, and that POST, PUT and DELETE really change the stored data.

**Manual verification** of the final version (`master`), in addition to the automated tests: every route was called with `curl`, with one valid and at least one invalid request per operation. Section 6 shows the requests and the real responses. It also includes the checks that the creation, update and deletion were actually applied.
