package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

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

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.time.OffsetDateTime;

@ExtendWith(MockitoExtension.class)
public class JpaChatDaoTest {
    
    @Mock 
    ChatPanacheRepository repo;
    
    @InjectMocks
    JpaChatDao dao;
    
    private UUID testChatId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final OffsetDateTime testTime = OffsetDateTime.now();
    
    Chat testChat = new Chat(testChatId, "How take care of monsteras.", testUserId, testTime);
    
    @Test
    void testCreate() {
        
        Chat newChat = dao.create(testChat);
        
        ArgumentCaptor<ChatEntity> entity = ArgumentCaptor.forClass(ChatEntity.class);
        verify(repo).persist(entity.capture());
        assertEquals(testChat, entity.getValue().toDomain());
        assertEquals(testChat, newChat);
    }
    
    @Test
    void testDelete() {
        when(repo.deleteById(testChatId))
            .thenReturn(true);
    
        boolean res = dao.delete(testChatId);
        
        assertTrue(res);
    }
    
    @Test
    void testGetById() {
        when(repo.findByIdOptional(testChatId))
            .thenReturn(Optional.of(ChatEntity.fromDomain(testChat)));
            
        Optional<Chat> chat = dao.getById(testChatId);
        
        assertEquals(Optional.of(testChat), chat);
    }
    
    @Test
    void testGetAll() {
        when(repo.listAll())
            .thenReturn(List.of(ChatEntity.fromDomain(testChat)));
            
        List<Chat> chats = dao.getAll();
        
        assertEquals(1, chats.size());
        assertEquals(List.of(testChat), chats);
    }
    
    @Test
    void testUpdate() {
        ChatEntity testEntity = ChatEntity.fromDomain(testChat);
        when(repo.findById(testChatId))
            .thenReturn(testEntity);
        
        Chat updatedChat = new Chat(testChatId, "How take care of poppys.", testUserId, testTime);
        
        boolean res = dao.update(updatedChat);
        assertTrue(res);
        assertEquals(updatedChat, testEntity.toDomain());
    }
    
    @Test
    void testSetTitle() {
        ChatEntity testEntity = ChatEntity.fromDomain(testChat);
        when(repo.findById(testChatId))
            .thenReturn(testEntity);
        
        boolean res = dao.setTitle(testChatId, "test");
        assertTrue(res);
        assertEquals("test", testEntity.getTitle());
    }
}
