package si.lj.uni.fri.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.lj.uni.fri.plantcare_chatbot.services.ChatsService;
import si.lj.uni.fri.plantcare_chatbot.api.ChatsResource;
import si.lj.uni.fri.plantcare_chatbot.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.model.NewMessage;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.UriBuilder;

import java.util.UUID;
import java.util.List;
import java.time.OffsetDateTime;
import java.net.URI;

import io.smallrye.mutiny.Multi;

@ExtendWith(MockitoExtension.class)
public class ChatsResourceTest {
    
    @Mock
    ChatsService service;
    
    @InjectMocks 
    ChatsResource resource;
    
    private final UUID testChatId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final OffsetDateTime testTime = OffsetDateTime.now();
    
    private final si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat chat = new si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat(
        testChatId, "Question about monsteras", testUserId, testTime
    );
    
    @Test
    void testCreateNewChat() {  
        when(service.createNewChat(any()))
            .thenReturn(chat);
            
        Chat newChat = resource.createNewChat();
        
        assertEquals(testChatId.toString(), newChat.getId().toString());
        assertEquals("Question about monsteras", newChat.getTitle());
        assertEquals(testTime, newChat.getCreatedAt());
    }
    
    @Test
    void testCreateNewMessage() {
        String prompt = "I water 10 times a day. Is it too much?";
        NewMessage msg = new NewMessage();
        msg.setContent(prompt);
        
        when(service.createNewMessage(testChatId, prompt))
            .thenReturn(
                Multi.createFrom().items(
                    "Do no",
                    "t wate",
                    "r that",
                    "much."
                )
            );
          
        List<String> res = resource.createNewMessage(testChatId, msg)
            .collect()
            .asList()
            .await()
            .indefinitely();
        
        assertEquals(
            List.of("Do no",
                    "t wate",
                    "r that",
                    "much."),
            res
        ); 
    }
    
    @Test
    void testGetSingleChat() {
        when(service.getSingleChat(testChatId))
            .thenReturn(chat);
        
        Chat res = resource.getSingleChat(testChatId);
        
        assertEquals(testChatId, res.getId());
        assertEquals("Question about monsteras", res.getTitle());
        assertEquals(testTime, res.getCreatedAt());
    }
    
    @Test
    void testGetAllChats() {
        when(service.getAllChats())
            .thenReturn(List.of(chat));
            
        assertEquals(
            1, resource.getAllChats().size()
        );
    }
    
}
