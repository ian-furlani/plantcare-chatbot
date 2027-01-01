package si.lj.uni.fri.plantcare_chatbot.api;

import org.eclipse.microprofile.jwt.JsonWebToken;
import io.quarkus.security.Authenticated;

import si.lj.uni.fri.plantcare_chatbot.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.model.Message;
import si.lj.uni.fri.plantcare_chatbot.model.NewMessage;
import si.lj.uni.fri.plantcare_chatbot.model.NewTitle;
import si.lj.uni.fri.plantcare_chatbot.model.Context;

import si.lj.uni.fri.plantcare_chatbot.services.ChatsService;

import jakarta.inject.Inject;

import io.smallrye.mutiny.Multi;
import io.smallrye.common.annotation.Blocking;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
@Authenticated
public class ChatsResource implements ChatsApi {
    
    @Inject
    ChatsService chats;
    
    @Inject
    JsonWebToken jwt;

    @Override
    public Chat createNewChat() {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));
        
        Chat newChat = toDto(chats.createNewChat(userId));
       
        return newChat;
    }

    @Override
    @Blocking
    public Multi<String> createNewMessage(UUID chatId, NewMessage message) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));
        Context context = message.getContext();
            
        if(context == null) {
            return chats.createNewMessage(chatId, message.getContent(), userId, jwt.getRawToken(), null);
        } else {
            return chats.createNewMessage(chatId, message.getContent(), userId, jwt.getRawToken(), toDomain(context));
        }
    }

    @Override
    public List<Chat> getAllChats() {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));
        
        return chats.getAllChats(userId).stream().map(ChatsResource::toDto).toList();
    }

    @Override
    public Chat getSingleChat(UUID chatId) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));
        
        return toDto(chats.getSingleChat(chatId, userId));
    }
    
    @Override
    public void deleteChat(UUID chatId) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));

        chats.deleteChat(chatId, userId);
    }
    
    @Override
    public List<Message> getAllMessages(UUID chatId) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));

        
        return chats.getAllMessages(chatId, userId).stream().map(ChatsResource::toDto).toList();
    }
    
    @Override
    public String getSummarizedTitle(UUID chatId) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));
        
        return chats.getSummarizedTitle(chatId, userId);
    }
    
    @Override
    public void setNewTitle(UUID chatId, NewTitle title) {
        UUID userId = UUID.fromString(jwt.getClaim("sub"));
        
        chats.setNewTitle(chatId, title.getTitle(), userId);
    }
    
    private static Chat toDto(si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat chat) {
        return new Chat()
            .id(chat.id())
            .title(chat.title())
            .createdAt(chat.createdAt());
    }
    
    private static Message toDto(si.lj.uni.fri.plantcare_chatbot.persistence.model.Message msg) {
        return new Message()
            .id(msg.messageId())
            .role(msg.role().name())
            .content(msg.contents())
            .timestamp(msg.timestamp());
    }
    
    private static si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat toDomain(Chat chat, UUID userId) {
        return new si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat(
                chat.getId(),
                chat.getTitle(),
                userId,
                chat.getCreatedAt()
        );
    }
    private static si.lj.uni.fri.plantcare_chatbot.persistence.model.Context toDomain(Context context) {
        return new si.lj.uni.fri.plantcare_chatbot.persistence.model.Context(
                context.getSpeciesId(),
                context.getOwnershipId()
        );
    }
}
