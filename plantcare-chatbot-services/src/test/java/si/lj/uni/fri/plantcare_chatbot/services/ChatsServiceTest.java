package si.lj.uni.fri.plantcare_chatbot.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaChatDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaMessageDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.MessageRole;

import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.time.OffsetDateTime;

import io.smallrye.mutiny.Multi;

@ExtendWith(MockitoExtension.class)
public class ChatsServiceTest {
    
    @Mock 
    JpaChatDao chatDao;
    
    @Mock 
    JpaMessageDao msgDao;
    
    @Mock 
    ChatbotAiService chatbot;
    
    @InjectMocks
    ChatsServiceImpl service;
    
    private final UUID testChatId = UUID.randomUUID();
    private final UUID testMsgId1 = UUID.randomUUID();
    private final UUID testMsgId2 = UUID.randomUUID();
    
    private final UUID testUserId = UUID.randomUUID();
    private final OffsetDateTime testTime = OffsetDateTime.now();
    
    Chat testChat = new Chat(testChatId, "How to take care of monsteras.", testUserId, testTime);
    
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
            
        when(chatbot.sendPrompt(content, context))
            .thenReturn(Multi.createFrom().items(
                    "Hello!",
                    " How a",
                    "re you",
                    "?"
                )
            );
        
        
        List<String> response = service
            .createNewMessage(testChatId, content)
            .collect()
            .asList()
            .await()
            .indefinitely();
        
        // check if user and chatbot msg were successfully created
        ArgumentCaptor<Message> msg = ArgumentCaptor.forClass(Message.class);
        verify(msgDao, times(2)).create(msg.capture());
        
        Message userMsgCapture = msg.getAllValues().get(0);
        
        assertEquals(testChatId, userMsgCapture.chatId());
        assertEquals(MessageRole.USER, userMsgCapture.role());
        assertEquals("Hello!", userMsgCapture.contents());
        
        Message chatMsgCapture = msg.getAllValues().get(1);
        
        assertEquals(testChatId, chatMsgCapture.chatId());
        assertEquals(MessageRole.ASSISTANT, chatMsgCapture.role());
        assertEquals("Hello! How are you?", chatMsgCapture.contents());
        
        assertEquals(response, List.of("Hello!", " How a", "re you", "?"));
    }
}
