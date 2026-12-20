package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;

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
    @JoinColumn(name = "chat", nullable = false)
    private ChatEntity chat;
    
    @Column(nullable = false)
    private OffsetDateTime timestamp;
    
    @Column(nullable = false)
    private String contents;
    
    static MessageEntity fromDomain(Message msg, ChatEntity chatRef) {
        MessageEntity newMsg = new MessageEntity();
        newMsg.id = msg.messageId();
        newMsg.map(msg);
        newMsg.chat = chatRef;
        return newMsg;
    }

    void map(Message msg) {
        senderRole = msg.role();
        timestamp = msg.timestamp();
        contents = msg.contents();
    }
    
    Message toDomain() {
        return new Message(id, chat.getId(), senderRole, timestamp, contents);
    }
}
