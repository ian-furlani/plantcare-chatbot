package si.lj.uni.fri.plantcare_chatbot.persistence.dao;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;

import java.util.UUID;
import java.util.List;
import java.util.Optional;


public interface MessageDao {
    
    public Message create(Message msg);
    
    public boolean delete(UUID id);
    
    public Optional<Message> getById(UUID id);
    
    public List<Message> getByChatId(UUID chatId);
    
    public String getChatHistory(UUID chatId);
    
    public List<Message> getAll();
    
    public boolean update(Message msg);
}
