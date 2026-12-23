package dev.samples.chat;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
public class ChatHub extends TextWebSocketHandler {
    private final JdbcTemplate db;
    private final ObjectMapper json;
    private final Map<WebSocketSession, Seat> clients = new LinkedHashMap<>();
    private static final Set<String> USERS = Set.of("lin","yu","mo");

    record Seat(String room, String user) {}
    record Draft(String tag, String body) {}
    record Line(long id, String sender, String body) {}

    public ChatHub(JdbcTemplate db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    static Seat resolve(String path) {
        String[] parts = path.split("/");
        if (parts.length != 4 || !USERS.contains(parts[3])) return null;
        String target = parts[2], user = parts[3];
        if ("group".equals(target)) return new Seat(target, user);
        if (!USERS.contains(target) || user.equals(target)) return null;
        String room = user.compareTo(target)<0 ? user+"-"+target : target+"-"+user;
        return new Seat(room, user);
    }

    List<Line> history(String room) {
        return db.query("""
            SELECT * FROM (SELECT id,sender,body FROM messages
                WHERE room=? ORDER BY id DESC LIMIT 50) recent ORDER BY id
            """, (rs,i) -> new Line(rs.getLong(1),rs.getString(2),rs.getString(3)),room);
    }

    // One monitor orders initial history and live broadcasts in this single-process demo.
    @Override
    public synchronized void afterConnectionEstablished(WebSocketSession session) throws IOException {
        Seat seat = resolve(session.getUri().getPath());
        if (seat==null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        session.sendMessage(new TextMessage(json.writeValueAsString(history(seat.room))));
        clients.put(session,seat);
    }

    synchronized boolean append(Seat seat, Draft draft) {
        if (draft==null || draft.body==null || draft.body.isBlank() || draft.body.length()>500
                || draft.tag==null || !draft.tag.matches("[a-zA-Z0-9_-]{1,64}")) return false;
        try {
            db.update("INSERT INTO messages(room,sender,tag,body) VALUES(?,?,?,?)",
                    seat.room,seat.user,draft.tag,draft.body.strip());
            return true;
        } catch (org.springframework.dao.DuplicateKeyException duplicate) {
            return false;
        }
    }

    @Override
    public synchronized void handleTextMessage(WebSocketSession session, TextMessage input) throws IOException {
        Seat seat = clients.get(session);
        if (seat==null) return;
        Draft draft;
        try {
            draft = json.readValue(input.getPayload(), Draft.class);
        } catch (com.fasterxml.jackson.core.JsonProcessingException invalid) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        if (!append(seat,draft)) return;
        var lines = history(seat.room);
        var packet = new TextMessage(json.writeValueAsString(List.of(lines.get(lines.size()-1))));
        for (var client : Map.copyOf(clients).entrySet()) {
            if (!client.getValue().room.equals(seat.room)) continue;
            try {
                client.getKey().sendMessage(packet);
            } catch (IOException | IllegalStateException disconnected) {
                clients.remove(client.getKey());
            }
        }
    }

    @Override
    public synchronized void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        clients.remove(session);
    }
}
