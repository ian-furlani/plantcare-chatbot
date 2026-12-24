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
    public boolean delete(UUID id) {
        return repo.deleteById(id);
    }
    
    @Override
    public Optional<Chat> getById(UUID id) {
        return repo.findByIdOptional(id).map(ChatEntity::toDomain);
    }
    
    @Override
    public List<Chat> getAll() {
        return repo.listAll().stream().map(ChatEntity::toDomain).toList();
    }
    
    @Override
    @Transactional
    public boolean update(Chat chat) {
        ChatEntity chatEntity = repo.findById(chat.id());
        
        if(chatEntity == null) {
            return false;
        }
        
        chatEntity.map(chat);
        return true;
    }
    
    @Override
    @Transactional
    public boolean setTitle(UUID chatId, String title) {
        ChatEntity chatEntity = repo.findById(chatId);
        
        if(chatEntity == null) {
            return false;
        }
        
        chatEntity.setTitle(title);
        return true;
    }
}

