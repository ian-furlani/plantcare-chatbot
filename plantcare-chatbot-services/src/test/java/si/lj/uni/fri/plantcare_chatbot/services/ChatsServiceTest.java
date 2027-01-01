package si.lj.uni.fri.plantcare_chatbot.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Context;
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
    
    Context testContext = new Context(UUID.randomUUID(), UUID.randomUUID());
    
    @Test
    void testGetAllChats() {
        when(chatDao.getAll(testUserId))
            .thenReturn(List.of(testChat));
            
        List<Chat> allChats = service.getAllChats(testUserId);
        
        assertEquals(List.of(testChat), allChats);
        assertEquals(1, allChats.size());
    }
    
    @Test
    void testGetSingleChat() {
        when(chatDao.getById(testChatId, testUserId))
            .thenReturn(Optional.of(testChat));
        
        Chat singleChat = service.getSingleChat(testChatId, testUserId);
        
        assertEquals(testChat, singleChat);
    }
    
    @Test
    void testGetSingleChatChatNotFoundException() {
        when(chatDao.getById(testChatId, testUserId))
            .thenReturn(Optional.empty());
            
        assertThrows(
            ChatNotFoundException.class,
            () -> service.getSingleChat(testChatId, testUserId)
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
        
        InvocationParameters params = InvocationParameters.from(Map.of("chatId", testChatId, "userId", testUserId, "accessToken", "token"));
         
        when(chatbot.sendPrompt(content, "general", testChatId, params))
            .thenReturn(Multi.createFrom().items(
                    "Hello!",
                    " How a",
                    "re you",
                    "?"
                )
            );
        
        Message msg1 = new Message(UUID.randomUUID(), testChatId, MessageRole.USER, testTime, "Hello");
        when(msgDao.create(any(Message.class), eq(testUserId)))
            .thenReturn(msg1);
        
        
        List<String> response = service
            .createNewMessage(testChatId, content, testUserId, "token", null)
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
            () -> service.createNewMessage(testChatId, "", testUserId, "token", testContext)
        );
    };
    
    @Test
    void testCreateNewMessageChatNotFoundException() {
        when(msgDao.create(any(Message.class), eq(testUserId)))
            .thenReturn(null);
            
        assertThrows(
            ChatNotFoundException.class,
            () -> service.createNewMessage(testChatId, "Hello", testUserId, "token", testContext)
        );
    }
    
    @Test
    void testDeleteChatChatNotFoundException() {
       
        assertThrows(
            ChatNotFoundException.class,
            () -> service.deleteChat(testChatId, testUserId)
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
        
        when(msgDao.getByChatId(testChatId, testUserId))
            .thenReturn(List.of(msg1, msg2));
            
        List<Message> messages = service.getAllMessages(testChatId, testUserId);
        assertEquals(List.of(msg1, msg2), messages); 
    }
    
    @Test
    void testGetSummarizedTitle() {
        String testHistory = "USER:Hello\nASSISTANT:Hello! How are you?";
        when(msgDao.getChatHistory(testChatId, testUserId))
            .thenReturn("USER:Hello\nASSISTANT:Hello! How are you?");

        String testTitle = "Greeting chat";
        when(chatbot.createTitle(testHistory))
            .thenReturn("Greeting chat");

        String title = service.getSummarizedTitle(testChatId, testUserId);

        assertEquals(testTitle, title);
        
    }
    
    @Test
    void testGetSummarizedTitleChatNotFoundException() {
        String testHistory = "USER:Hello\nASSISTANT:Hello! How are you?";
        when(msgDao.getChatHistory(testChatId, testUserId))
            .thenReturn(null);

        assertThrows(
            ChatNotFoundException.class,
            () -> service.getSummarizedTitle(testChatId, testUserId)
        );
    }

    @Test
    void testSetNewTitle() {
        when(chatDao.setTitle(testChatId, "New Title", testUserId))
            .thenReturn(true);

        service.setNewTitle(testChatId, "New Title", testUserId);

        ArgumentCaptor<String> chatTitle = ArgumentCaptor.forClass(String.class);
        verify(chatDao).setTitle(eq(testChatId), chatTitle.capture(), eq(testUserId));
        assertEquals("New Title", chatTitle.getValue());
    }
}
