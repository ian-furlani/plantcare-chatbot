package si.lj.uni.fri.plantcare_chatbot.services;

import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;

import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaChatDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaMessageDao;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.ws.rs.NotFoundException;

import jakarta.inject.Inject;

import java.util.List;
import java.util.UUID;
import java.time.OffsetDateTime;

import io.smallrye.mutiny.Multi;

@ApplicationScoped
public class ChatsServiceImpl implements ChatsService {
    
    @Inject
    ChatbotAiService chatbot;
    
    @Inject
    JpaChatDao chatDao;
    
    @Inject
    JpaMessageDao msgDao;
    
    @Override
    public List<Chat> getAllChats() {
        return chatDao.getAll();
    }
    
    @Override
    public Chat getSingleChat(UUID chatId) {
        // for now throw generic error, in the future implement custom errors
        return chatDao.getById(chatId)
            .orElseThrow(() -> new NotFoundException("Plant not found")); 
    }
    
    @Override
    public Multi<String> createNewChat(UUID userId) {
        UUID chatId = UUID.randomUUID();
        String title = "New chat";
        OffsetDateTime createdAt = OffsetDateTime.now();
        
        Chat newChat = new Chat(chatId, title, userId, createdAt);
        chatDao.create(newChat);
        
        // for now all chats will be general. In the future pass
        // context based on the current plant page
        String chatContext = "general chat";
        
        return chatbot.sendInitialPrompt(chatContext);
    }
    
    @Override
    public Multi<String> createNewMessage(UUID chatId, String content) {
        
        String context = msgDao.getChatHistory(chatId);
        
        return chatbot.sendPrompt(content, context);
    }
}
