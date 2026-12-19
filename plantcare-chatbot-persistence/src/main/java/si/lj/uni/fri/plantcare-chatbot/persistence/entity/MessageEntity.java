package si.lj.uni.fri.plantcare_chatbot.persistence.entity;

import jakarta.persistence.*;

import java.util.UUID;
import java.time.OffsetDateTime;

@Entity
@Table(name="messages")
public class MessageEntity {
    
    @Id
    private UUID id;
    
    /* specifies the sender of the message */
    @Enumerated(EnumType.STRING)
    @Column(name ="sender_role", nullable = false)
    private MessageRole senderRole;
    
    @ManyToOne
    @JoinColumn(name = "chat_id", nullable = false)
    private ChatEntity chatId;
    
    @Column(nullable = false)
    private OffsetDateTime timestamp;
    
    @Column(nullable = false)
    private String contents;
    
}
