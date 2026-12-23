package dev.samples.chat;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class SocketRoutes implements WebSocketConfigurer {
    private final ChatHub chat;

    public SocketRoutes(ChatHub chat) {
        this.chat = chat;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry routes) {
        routes.addHandler(chat, "/ws/*/*").setAllowedOrigins("http://127.0.0.1:4184");
    }
}
