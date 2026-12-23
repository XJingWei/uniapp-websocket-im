package dev.samples.chat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:chat;DB_CLOSE_DELAY=-1")
class ChatHubTest {
    @Autowired ChatHub chat;

    @Test void pairOrderDoesNotChangeRoom() {
        var a = ChatHub.resolve("/ws/lin/yu");
        var b = ChatHub.resolve("/ws/yu/lin");
        assertEquals(a.room(),b.room());
        assertNotEquals(a.room(),ChatHub.resolve("/ws/mo/yu").room());
        assertNull(ChatHub.resolve("/ws/lin/lin"));
        assertNull(ChatHub.resolve("/ws/group/unknown"));
    }

    @Test void duplicatesAreScopedBySenderAndConversation() {
        var a = ChatHub.resolve("/ws/yu/lin");
        var draft = new ChatHub.Draft("abc","Hello");
        assertTrue(chat.append(a,draft));
        assertFalse(chat.append(a,draft));
        assertTrue(chat.append(ChatHub.resolve("/ws/lin/yu"),draft));
        assertFalse(chat.append(a,new ChatHub.Draft("b"," ")));
        assertEquals(2,chat.history(a.room()).size());
        assertTrue(chat.history("lin-mo").isEmpty());
    }

    @Test void replayIsOrderedAndBounded() {
        var seat = ChatHub.resolve("/ws/group/mo");
        for (int j=0;j<55;j++) chat.append(seat,new ChatHub.Draft("x"+j,"line"+j));
        var lines = chat.history("group");
        assertEquals(50,lines.size());
        assertEquals("line5",lines.get(0).body());
        assertEquals("line54",lines.get(49).body());
    }
}
