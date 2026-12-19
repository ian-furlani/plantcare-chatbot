package si.lj.uni.fri.plantcare_chatbot.persistence.entity;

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
    
}
