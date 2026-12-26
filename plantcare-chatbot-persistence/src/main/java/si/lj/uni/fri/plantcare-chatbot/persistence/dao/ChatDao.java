package si.lj.uni.fri.plantcare_chatbot.persistence.dao;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface ChatDao {
    
    public Chat create(Chat chat);
    
    public boolean delete(UUID id, UUID userId);
    
    public Optional<Chat> getById(UUID id, UUID userId);
    
    public List<Chat> getAll(UUID userId);
    
    public boolean update(Chat chat, UUID userId);
    
    public boolean setTitle(UUID chatId, String title, UUID userId);
}
