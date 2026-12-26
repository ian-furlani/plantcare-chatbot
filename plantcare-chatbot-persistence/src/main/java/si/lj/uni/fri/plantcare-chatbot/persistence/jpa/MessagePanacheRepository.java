package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.UUID;
import java.util.List;

@ApplicationScoped
public class MessagePanacheRepository implements PanacheRepositoryBase<MessageEntity, UUID> {
    @Inject
    EntityManager em;
    
    public ChatEntity getReference(UUID chatId) {
        return em.find(ChatEntity.class, chatId);
    }
     
    public List<MessageEntity> getMsgByChatId(UUID chatId, UUID userId) {
        return find(
            "chat.id = ?1 and chat.userId = ?2",
            chatId,
            userId
        ).list();
    }    
}
