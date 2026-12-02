package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.JsonParseException;
import io.javalin.config.RouterConfig;
import io.javalin.config.RoutesConfig;
import io.javalin.http.HttpStatus;

import java.util.NoSuchElementException;

import static software.ulpgc.katas.infrastructure.adapters.JsonHttp.sendError;

public class ErrorHandler {
    private static final String INVALID_JSON = "The body of request is not a valid JSON book";

    public static void register(RoutesConfig routes){
        routes.exception(IllegalArgumentException.class, (e, ctx) -> sendError(ctx, HttpStatus.BAD_REQUEST, e.getMessage()));
        routes.exception(NoSuchElementException.class, (e, ctx) -> sendError(ctx, HttpStatus.NOT_FOUND, e.getMessage()));
        routes.exception(JsonParseException.class, (e, ctx) -> sendError(ctx, HttpStatus.BAD_REQUEST, INVALID_JSON));
    }
}
