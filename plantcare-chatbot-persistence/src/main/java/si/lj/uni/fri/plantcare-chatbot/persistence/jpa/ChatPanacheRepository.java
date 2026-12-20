package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.ChatEntity;

import java.util.UUID;

@ApplicationScoped
public class ChatPanacheRepository implements PanacheRepositoryBase<ChatEntity, UUID> {
}
