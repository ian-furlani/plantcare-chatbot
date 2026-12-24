package si.lj.uni.fri.plantcare_chatbot.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.langchain4j.invocation.InvocationParameters;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaChatDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaMessageDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.MessageRole;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.MessagePanacheRepository;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.ChatEntity;

import si.lj.uni.fri.plantcare_chatbot.services.exceptions.ChatNotFoundException;
import si.lj.uni.fri.plantcare_chatbot.services.exceptions.MessageIsEmptyException;
import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;

import java.util.UUID;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.time.OffsetDateTime;

import jakarta.ws.rs.core.Response;

import io.smallrye.mutiny.Multi;

@ExtendWith(MockitoExtension.class)
public class ChatsServiceTest {
    
    @Mock 
    JpaChatDao chatDao;
    
    @Mock 
    JpaMessageDao msgDao;
    
    @Mock
    MessagePanacheRepository msgRepo;
        
    @Mock 
    ChatbotAiService chatbot;
    
    @InjectMocks
    ChatsServiceImpl service;
    
    private final UUID testChatId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final OffsetDateTime testTime = OffsetDateTime.now();
    
    Chat testChat = new Chat(testChatId, "How to take care of monsteras.", testUserId, testTime);
    ChatEntity testChatEntity = ChatEntity.fromDomain(testChat);
    
    @Test
    void testGetAllChats() {
        when(chatDao.getAll())
            .thenReturn(List.of(testChat));
            
        List<Chat> allChats = service.getAllChats();
        
        assertEquals(List.of(testChat), allChats);
        assertEquals(1, allChats.size());
    }
    
    @Test
    void testGetSingleChat() {
        when(chatDao.getById(testChatId))
            .thenReturn(Optional.of(testChat));
        
        Chat singleChat = service.getSingleChat(testChatId);
        
        assertEquals(testChat, singleChat);
    }
    
    @Test
    void testGetSingleChatChatNotFoundException() {
        when(chatDao.getById(testChatId))
            .thenReturn(Optional.empty());
            
        assertThrows(
            ChatNotFoundException.class,
            () -> service.getSingleChat(testChatId)
        );
    };
    
    @Test
    void testCreateNewChat() {
        Chat newChat = service.createNewChat(testUserId);

        ArgumentCaptor<Chat> chat = ArgumentCaptor.forClass(Chat.class);
        verify(chatDao).create(chat.capture());
        assertEquals(newChat, chat.getValue());   
    }
    
    @Test
    void testCreateNewMessage() {
        String content = "Hello!";
        
        String context = "USER: Starting chat\nYOU: Ok\n"; 
        when(msgDao.getChatHistory(testChatId))
            .thenReturn(context);
            
        InvocationParameters params = InvocationParameters.from(Map.of("chatId", testChatId));
            
        when(chatbot.sendPrompt(content, context, params))
            .thenReturn(Multi.createFrom().items(
                    "Hello!",
                    " How a",
                    "re you",
                    "?"
                )
            );
        
        Message msg1 = new Message(UUID.randomUUID(), testChatId, MessageRole.USER, testTime, "Hello");
        when(msgDao.create(any()))
            .thenReturn(msg1);
        
        Message msg2 = new Message(UUID.randomUUID(), testChatId, MessageRole.ASSISTANT, testTime, "Hello! How are you?");
        when(msgDao.create(any()))
            .thenReturn(msg2);
        
        List<String> response = service
            .createNewMessage(testChatId, content)
            .collect()
            .asList()
            .await()
            .indefinitely();
        
        assertEquals(response, List.of("Hello!", " How a", "re you", "?"));
    }
    
    
    @Test
    void testCreateNewMessageEmptyMessageException() {
        assertThrows(
            MessageIsEmptyException.class,
            () -> service.createNewMessage(testChatId, "")
        );
    };
    
    @Test
    void testCreateNewMessageChatNotFoundException() {
        when(msgDao.create(any()))
            .thenReturn(null);
            
        assertThrows(
            ChatNotFoundException.class,
            () -> service.createNewMessage(testChatId, "Hello")
        );
    }
    
    @Test
    void testDeleteChatChatNotFoundException() {
       
        assertThrows(
            ChatNotFoundException.class,
            () -> service.deleteChat(testChatId)
        );
    }
    
    @Test
    void testGetAllMessages() {
        Message msg1 = new Message(
            UUID.randomUUID(), 
            testChatId,
            MessageRole.USER,
            testTime,
            "Hello"
        );
        
        Message msg2 = new Message(
            UUID.randomUUID(), 
            testChatId,
            MessageRole.ASSISTANT,
            testTime,
            "Hello, how are you."
        );
        
        when(msgDao.getByChatId(testChatId))
            .thenReturn(List.of(msg1, msg2));
            
        List<Message> messages = service.getAllMessages(testChatId);
        assertEquals(List.of(msg1, msg2), messages); 
    }
}
