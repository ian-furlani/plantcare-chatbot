package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.UUID;

@ApplicationScoped
public class MessagePanacheRepository implements PanacheRepositoryBase<MessageEntity, UUID> {
    
    @Inject
    EntityManager em;
    
    public ChatEntity getReference(UUID chatId) {
        return em.getReference(ChatEntity.class, chatId);
    }
}
