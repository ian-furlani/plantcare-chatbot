package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheQuery;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.time.OffsetDateTime;


@ExtendWith(MockitoExtension.class)
public class JpaMessageDaoTest {
    
    @Mock
    MessagePanacheRepository repo;
 
    @Mock
    PanacheQuery<MessageEntity> query;
 
    @InjectMocks
    JpaMessageDao dao;
    
    
    private final UUID testMessageId = UUID.randomUUID();
    private final UUID testChatId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final OffsetDateTime testTime = OffsetDateTime.now();
    
    Message testMessage = new Message(testMessageId, testChatId, MessageRole.USER, testTime, "What is wrong with my plant?");
    
    Chat testChat = new Chat(testChatId, "How take care of monsteras.", testUserId, testTime);
    ChatEntity testChatEntity =  ChatEntity.fromDomain(testChat);
    
    @Test
    void testCreate() {
        when(repo.getReference(testChatId))
            .thenReturn(testChatEntity);
        
        Message newMsg = dao.create(testMessage);
        
        ArgumentCaptor<MessageEntity> entity = ArgumentCaptor.forClass(MessageEntity.class);
        verify(repo).persist(entity.capture());
        assertEquals(testMessage, entity.getValue().toDomain());
        assertEquals(testMessage, newMsg);
    }
    
    @Test
    void testDelete() {
        when(repo.deleteById(testMessageId))
            .thenReturn(true);
        
        assertTrue(dao.delete(testMessageId));
    }
    
    @Test
    void testGetById() {
        when(repo.findByIdOptional(testMessageId))
            .thenReturn(Optional.of(MessageEntity.fromDomain(testMessage, testChatEntity)));
         
        Optional<Message> newMsg = dao.getById(testMessageId);
        
        assertEquals(Optional.of(testMessage), newMsg);
    }
    
    @Test
    void testGetByChatId() {
        when(repo.find("chat.id", testChatId))
            .thenReturn(query);
        
        when(query.list())
            .thenReturn(List.of(MessageEntity.fromDomain(testMessage, testChatEntity)));
        
        List<Message> msgList = dao.getByChatId(testChatId);
        
        assertEquals(List.of(testMessage), msgList);
        assertEquals(1, msgList.size());
    }
    
    @Test
    void testGetAll() {
        when(repo.listAll())
            .thenReturn(List.of(MessageEntity.fromDomain(testMessage, testChatEntity)));
            
        List<Message> msgList = dao.getAll();
        
        assertEquals(List.of(testMessage), msgList);
        assertEquals(1, msgList.size());
    }
    
    @Test
    void testUpdate() {
        MessageEntity msgEntity = MessageEntity.fromDomain(testMessage, testChatEntity);
        when(repo.findById(testMessageId))
            .thenReturn(msgEntity);
        
        OffsetDateTime newTime = OffsetDateTime.now();
        Message updatedMsg = new Message(testMessageId, testChatId, MessageRole.USER, newTime, "Can you give me more tips?");
        
        boolean res = dao.update(updatedMsg);
        
        assertTrue(res);
        assertEquals(msgEntity.toDomain(), updatedMsg);
    }
    
    @Test
    void testGetChatHistory() {
        Message testUserMessage = new Message(
            testMessageId, 
            testChatId, 
            MessageRole.USER, 
            testTime, 
            "Hello"
        );
   
        Message testChatMessage = new Message(
            testMessageId, 
            testChatId, 
            MessageRole.ASSISTANT, 
            testTime, 
            "Hello! How are you?"
        );
   
        
        when(repo.find("chat.id", testChatId))
            .thenReturn(query);
       
        when(query.list())
            .thenReturn(
                List.of(
                    MessageEntity.fromDomain(testUserMessage, testChatEntity), 
                    MessageEntity.fromDomain(testChatMessage, testChatEntity)
                )
            );
            
        String history = dao.getChatHistory(testChatId);
        
        assertEquals(
            "USER: Hello\nYOU: Hello! How are you?",
            history
        );
    }
}
