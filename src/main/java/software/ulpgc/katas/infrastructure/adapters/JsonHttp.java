package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.stream.Gatherer;

public class JsonHttp {
    private static final Gson GSON = new Gson();

    public static <T> T body(Context ctx, Class<T> type) {
        return GSON.fromJson(ctx.body(), type);
    }

    public static int intPathParam(Context ctx, String name){
        try {
            return Integer.parseInt(ctx.pathParam(name));
        } catch (NumberFormatException e){
            throw new IllegalArgumentException("The " + name + " must be a int number: " + ctx.pathParam(name));
        }
    }

    public static void send(Context ctx, HttpStatus status, Object body){
        ctx.status(status).contentType("application/json").result(GSON.toJson(body));
    }

    public static void sendError(Context ctx, HttpStatus status, String message){
        JsonObject error = new JsonObject();
        error.addProperty("status", status.getCode());
        error.addProperty("message", message);
        send(ctx, status, error);
    }
}
