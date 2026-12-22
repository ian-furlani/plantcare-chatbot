package si.lj.uni.fri.plantcare_chatbot.api;

import si.lj.uni.fri.plantcare_chatbot.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.model.Message;
import si.lj.uni.fri.plantcare_chatbot.model.NewMessage;

import si.lj.uni.fri.plantcare_chatbot.services.ChatsService;

import jakarta.inject.Inject;

import io.smallrye.mutiny.Multi;
import io.smallrye.common.annotation.Blocking;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ChatsResource implements ChatsApi {
    
    @Inject
    ChatsService chats;
    
    // for now we use mock user id as we haven't yet implemented 
    // jwt tokens and can't extract the id from it
    UUID mockUserId = UUID.randomUUID();

    @Override
    public Chat createNewChat() {
        Chat newChat = toDto(chats.createNewChat(mockUserId));
       
        return newChat;
    }

    @Override
    @Blocking
    public Multi<String> createNewMessage(UUID chatId, NewMessage message) {
        
        return chats.createNewMessage(chatId, message.getContent());
    }

    @Override
    public List<Chat> getAllChats() {
        return chats.getAllChats().stream().map(ChatsResource::toDto).toList();
    }

    @Override
    public Chat getSingleChat(UUID chatId) {
        return toDto(chats.getSingleChat(chatId));
    }
    
    private static Chat toDto(si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat chat) {
        return new Chat()
            .id(chat.id())
            .title(chat.title())
            .createdAt(chat.createdAt());
    }
    
    private static si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat toDomain(Chat chat, UUID userId) {
        return new si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat(
                chat.getId(),
                chat.getTitle(),
                userId,
                chat.getCreatedAt()
        );
    }
}
