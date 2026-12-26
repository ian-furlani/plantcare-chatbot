package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;

import jakarta.persistence.*;

import java.util.UUID;
import java.time.OffsetDateTime;

@Entity
@Table(name = "chats")
public class ChatEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = true, length = 127)
    private String title;
    
    @Column(nullable = false, name = "user_id")
    private UUID userId;
    
    @Column(nullable = false, name = "created_at")
    private OffsetDateTime createdAt;
    
    public UUID getId() {
        return id;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setTitle(String newTitle) {
        title = newTitle;
    }
    
    public String getTitle() {
        return title;
    }
    
    public static ChatEntity fromDomain(Chat chat) {
        ChatEntity chatEntity = new ChatEntity();
        chatEntity.id = chat.id();
        chatEntity.map(chat);
        
        return chatEntity;
    }
    
    void map(Chat chat) {
        title = chat.title();
        userId = chat.userId();
        createdAt = chat.createdAt();
    }
    
    Chat toDomain() {
        return new Chat(id, title, userId, createdAt);
    }
}
