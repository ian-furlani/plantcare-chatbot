package si.lj.uni.fri.plantcare_chatbot.services;

import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;
import dev.langchain4j.invocation.InvocationParameters;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;

import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaChatDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaMessageDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.MessageRole;

import si.lj.uni.fri.plantcare_chatbot.services.exceptions.MessageIsEmptyException;
import si.lj.uni.fri.plantcare_chatbot.services.exceptions.ChatNotFoundException;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import java.util.List;
import java.util.Map;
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
    public List<Chat> getAllChats(UUID userId) {
        return chatDao.getAll(userId);
    }
    
    @Override
    public Chat getSingleChat(UUID chatId, UUID userId) {
        // for now throw generic error, in the future implement custom errors
        return chatDao.getById(chatId, userId)
            .orElseThrow(() -> new ChatNotFoundException(chatId)); 
    }
    
    @Override
    public Chat createNewChat(UUID userId) {
        
        UUID chatId = UUID.randomUUID();
        String title = "New chat";
        OffsetDateTime createdAt = OffsetDateTime.now();
        
        Chat newChat = new Chat(chatId, title, userId, createdAt);
        chatDao.create(newChat);
        
        return newChat;
    }
    
    
    @Override
    public Multi<String> createNewMessage(UUID chatId, String content, UUID userId) {
        
        if(content.isEmpty()) {
            throw new MessageIsEmptyException();
        }
        
        // create user message instance and save it to db
        UUID msgId = UUID.randomUUID();
        OffsetDateTime timestamp = OffsetDateTime.now();
        Message newMsg = new Message(msgId, chatId, MessageRole.USER, timestamp, content);
        newMsg = msgDao.create(newMsg, userId);
        
        if(newMsg == null) {
            throw new ChatNotFoundException(chatId);
        }
        
        
        // prepare some fields for chatbot message              
        UUID chatMsgId = UUID.randomUUID();
        StringBuilder chatbotMsg = new StringBuilder(); 
        
        // construct string from past messages to pass as context
        String context = msgDao.getChatHistory(chatId, userId);
        
        InvocationParameters params = InvocationParameters.from(
            Map.of(
                "chatId", chatId,
                "userId", userId
            )
        );
        
        // chatbot response stream. On completion construct the chatbot message and save to db
        Multi<String> response = chatbot.sendPrompt(content, context, params)
            .onItem()
            .invoke(chatbotMsg::append)
            .onCompletion()
            .invoke(() -> {
                OffsetDateTime chatTimestamp = OffsetDateTime.now();

                Message chatMsg = new Message(
                    chatMsgId, 
                    chatId, 
                    MessageRole.ASSISTANT, 
                    chatTimestamp, 
                    chatbotMsg.toString()
                );
                msgDao.create(chatMsg, userId);

            });
        
        return response;
    }
    
    @Override
    public void deleteChat(UUID chatId, UUID userId) {
        if(!chatDao.delete(chatId, userId)) {
            throw new ChatNotFoundException(chatId);
        }
    } 
    
    @Override
    public List<Message> getAllMessages(UUID chatId, UUID userId) {
        return msgDao.getByChatId(chatId, userId);
    }
}
