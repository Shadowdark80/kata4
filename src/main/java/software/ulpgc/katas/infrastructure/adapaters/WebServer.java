package software.ulpgc.katas.infrastructure.adapaters;

import io.javalin.Javalin;

public class WebServer {
    private final Javalin app;

    public WebServer(BookController controller) {
        this.app = Javalin.create(config -> {
            controller.register(config.routes);
            ErrorHandler.register(config.routes);
        });
    }

    public WebServer start(int port){
        app.start(port);
        return this;
    }

    public int port(){
        return app.port();
    }

    public void stop() {
        app.stop();
    }
}
