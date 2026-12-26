package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.ChatEntity;

import java.util.UUID;
import java.util.Optional;

@ApplicationScoped
public class ChatPanacheRepository implements PanacheRepositoryBase<ChatEntity, UUID> {
    
    public boolean deleteChat(UUID chatId, UUID userId) {
        return delete(
            "id = ?1 and userId = ?2",
            chatId,
            userId
        ) > 0;
        
    }
    
    public Optional<ChatEntity> findChatById(UUID chatId, UUID userId) {
        return find(
            "id = ?1 and userId = ?2",
            chatId,
            userId 
        ).firstResultOptional();        
    }

    
}
