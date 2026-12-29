package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;
import si.lj.uni.fri.plantcare_chatbot.persistence.dao.MessageDao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.stream.Collectors;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@ApplicationScoped
public class JpaMessageDao implements MessageDao {
    
    @Inject 
    MessagePanacheRepository repo;
    
    @Override
    @Transactional
    public Message create(Message msg, UUID userId) {
        ChatEntity chat = repo.getReference(msg.chatId());
        
        if(chat == null) {
            return null;
        } else if (!chat.getUserId().equals(userId)) {
            return null;
        }
        
        repo.persist(MessageEntity.fromDomain(msg, chat));
        
        return msg;
    }
    
    @Override
    @Transactional
    public boolean delete(UUID id) {
        return repo.deleteById(id);
    }
    
    @Override
    public Optional<Message> getById(UUID id) {
        return repo.findByIdOptional(id).map(MessageEntity::toDomain);
    }
    
    @Override
    public List<Message> getByChatId(UUID chatId, UUID userId) {
        return repo.getMsgByChatId(chatId, userId)
                .stream()
                .map(MessageEntity::toDomain)
                .toList();
    } 
    
    @Override
    public String getChatHistory(UUID chatId, UUID userId) {
        List<MessageEntity> messages = repo.getMsgByChatId(chatId, userId);
        
        if(messages.isEmpty()) {
            return null;
        }
        
        return messages
                .stream()
                .map(message -> formatMessageContents(message.toDomain()))
                .collect(Collectors.joining("\n"));
    }
    
    @Override
    @Transactional
    public boolean update(Message msg) {
        MessageEntity msgEntity = repo.findById(msg.messageId());
        
        if(msgEntity == null) {
            return false;
        }
        
        msgEntity.map(msg);
        return true;
    }
    
    private String formatMessageContents(Message msg) {
        String message = new String();
        
        switch(msg.role()) {
            case MessageRole.ASSISTANT:
                message += "YOU: ";
                break;
                
            case MessageRole.USER:
                message += "USER: ";
                break;
            
            case MessageRole.SYSTEM:
                message += "SYSTEM ";
                break;
        }
        
        message += msg.contents();
        
        return message;
    }
}

