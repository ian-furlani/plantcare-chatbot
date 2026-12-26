package si.lj.uni.fri.plantcare_chatbot.persistence.jpa;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.persistence.dao.ChatDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.ChatEntity;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@ApplicationScoped
public class JpaChatDao implements ChatDao {
    
    @Inject
    ChatPanacheRepository repo;
    
    @Override
    @Transactional
    public Chat create(Chat chat) {
        repo.persist(ChatEntity.fromDomain(chat));
        
        return chat;
    }
    
    @Override
    @Transactional
    public boolean delete(UUID id, UUID userId) {
        return repo.deleteChat(id, userId);
    }
    
    @Override
    public Optional<Chat> getById(UUID id, UUID userId) {
        return repo.findChatById(id, userId).map(ChatEntity::toDomain);
    }
    
    @Override
    public List<Chat> getAll(UUID userId) {
        return repo
            .find("userId", userId)
            .list()
            .stream()
            .map(ChatEntity::toDomain)
            .toList();
    }
    
    @Override
    @Transactional
    public boolean update(Chat chat, UUID userId) {
        ChatEntity chatEntity = repo.findById(chat.id());
        
        if(chatEntity == null) {
            return false;
        } else if(!chatEntity.getUserId().equals(userId)) {
            return false;
        }
        
        chatEntity.map(chat);
        return true;
    }
    
    @Override
    @Transactional
    public boolean setTitle(UUID chatId, String title, UUID userId) {
        ChatEntity chatEntity = repo.findById(chatId);
        
        if(chatEntity == null) {
            return false;
        } else if(!chatEntity.getUserId().equals(userId)) {
            return false;
        }
        
        chatEntity.setTitle(title);
        return true;
    }
}

