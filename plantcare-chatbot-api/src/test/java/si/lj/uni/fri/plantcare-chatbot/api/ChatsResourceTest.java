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
import si.lj.uni.fri.plantcare_chatbot.model.Message;
import si.lj.uni.fri.plantcare_chatbot.model.NewMessage;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.MessageRole;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.UriBuilder;

import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.UUID;
import java.util.List;
import java.time.OffsetDateTime;
import java.net.URI;

import io.smallrye.mutiny.Multi;

@ExtendWith(MockitoExtension.class)
public class ChatsResourceTest {
    
    @Mock
    ChatsService service;
    
    @Mock
    JsonWebToken jwt;
    
    @InjectMocks 
    ChatsResource resource;
    
    private final UUID testChatId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final OffsetDateTime testTime = OffsetDateTime.now();
    
    private final si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat chat = new si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat(
        testChatId, "Question about monsteras", testUserId, testTime
    );
    
    private final si.lj.uni.fri.plantcare_chatbot.persistence.model.Context testContext = new si.lj.uni.fri.plantcare_chatbot.persistence.model.Context(
        UUID.randomUUID(),  UUID.randomUUID()
    );
    
    @Test
    void testCreateNewChat() {  
        when(jwt.getClaim("sub"))
            .thenReturn(testUserId.toString());
        
        when(service.createNewChat(any()))
            .thenReturn(chat);
            
        Chat newChat = resource.createNewChat();
        
        assertEquals(testChatId.toString(), newChat.getId().toString());
        assertEquals("Question about monsteras", newChat.getTitle());
        assertEquals(testTime, newChat.getCreatedAt());
    }
    
    @Test
    void testCreateNewMessage() {
        when(jwt.getClaim("sub"))
            .thenReturn(testUserId.toString());
        
        String prompt = "I water 10 times a day. Is it too much?";
        NewMessage msg = new NewMessage();
        msg.setContent(prompt);
        
        when(jwt.getRawToken())
            .thenReturn("token");

        when(service.createNewMessage(testChatId, prompt, testUserId, "token", null))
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
        when(jwt.getClaim("sub"))
            .thenReturn(testUserId.toString());
        
        when(service.getSingleChat(testChatId, testUserId))
            .thenReturn(chat);
        
        Chat res = resource.getSingleChat(testChatId);
        
        assertEquals(testChatId, res.getId());
        assertEquals("Question about monsteras", res.getTitle());
        assertEquals(testTime, res.getCreatedAt());
    }
    
    @Test
    void testGetAllChats() {
        when(jwt.getClaim("sub"))
            .thenReturn(testUserId.toString());
        
        when(service.getAllChats(testUserId))
            .thenReturn(List.of(chat));
            
        assertEquals(
            1, resource.getAllChats().size()
        );
    }
    
    @Test
    void testGetAllMessages() {
        when(jwt.getClaim("sub"))
            .thenReturn(testUserId.toString());
            
        si.lj.uni.fri.plantcare_chatbot.persistence.model.Message msg1 =
        new si.lj.uni.fri.plantcare_chatbot.persistence.model.Message(
            UUID.randomUUID(), 
            testChatId,
            MessageRole.USER,
            testTime,
            "Hello"
        );
        
        si.lj.uni.fri.plantcare_chatbot.persistence.model.Message msg2 = 
        new si.lj.uni.fri.plantcare_chatbot.persistence.model.Message(
            UUID.randomUUID(), 
            testChatId,
            MessageRole.ASSISTANT,
            testTime,
            "Hello, how are you."
        );
        when(service.getAllMessages(testChatId, testUserId))
            .thenReturn(List.of(msg1, msg2));
        
        List<Message> messages = resource.getAllMessages(testChatId);
        
        assertEquals(msg1.messageId(), messages.get(0).getId());
        assertEquals(msg1.role().name(), messages.get(0).getRole());
        assertEquals(msg1.timestamp(), messages.get(0).getTimestamp());
        assertEquals(msg1.contents(), messages.get(0).getContent());
        
        assertEquals(msg2.messageId(), messages.get(1).getId());
        assertEquals(msg2.role().name(), messages.get(1).getRole());
        assertEquals(msg2.timestamp(), messages.get(1).getTimestamp());
        assertEquals(msg2.contents(), messages.get(1).getContent());
    }

    @Test
    void testGetSummarizedTitle() {
        when(jwt.getClaim("sub"))
            .thenReturn(testUserId.toString());
        
        
        when(service.getSummarizedTitle(testChatId, testUserId))
            .thenReturn("Test chat");

        String title = resource.getSummarizedTitle(testChatId);
        assertEquals("Test chat", title);
    }

}
        
