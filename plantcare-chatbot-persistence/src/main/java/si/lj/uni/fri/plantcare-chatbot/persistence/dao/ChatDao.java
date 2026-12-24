package si.lj.uni.fri.plantcare_chatbot.persistence.dao;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface ChatDao {
    
    public Chat create(Chat chat);
    
    public boolean delete(UUID id);
    
    public Optional<Chat> getById(UUID id);
    
    public List<Chat> getAll();
    
    public boolean update(Chat chat);
    
    public boolean setTitle(UUID chatId, String title);
}
