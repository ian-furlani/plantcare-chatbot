package si.uni.lj.fri.plantcare_chatbot.persistence;

import jakarta.persistence.*;

import java.util.UUID;
import java.time.OffsetDateTime;

@Entity
@Table(name="message")
public class MessageEntity {
    
    @Id
    private UUID id;
    
    /* specifies the sender of the message */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageRole role;
    
    @ManyToOne
    @JoinColumn(name = "chat_id", nullable = false)
    private ChatEntity chatId;
    
    @Column(nullable = false)
    private OffsetDateTime timestamp;
    
    @Column(nullable = false)
    private String text;
    
}
