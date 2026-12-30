package si.lj.uni.fri.plantcare_chatbot.services;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Context;

import java.util.List;
import java.util.UUID;

import io.smallrye.mutiny.Multi;


public interface ChatsService {
    
    public List<Chat> getAllChats(UUID userId);
    
    public Chat getSingleChat(UUID chatId, UUID userId);
    
    // creates a new chat by ending the first message to the chatbot
    // and streaming its response 
    public Chat createNewChat(UUID userId);
    
    // creates a new message linked to existing chat, sends the contents
    // to chatbot and streams the response
    public Multi<String> createNewMessage(UUID chatId, String content, UUID userId, String accessToken, Context context);
    
    public void deleteChat(UUID chatId, UUID userId);
    
    public List<Message> getAllMessages(UUID chatId, UUID userId);
    
    public String getSummarizedTitle(UUID chatId, UUID userId);
    
    public void setNewTitle(UUID chatId, String title, UUID userId);
}
