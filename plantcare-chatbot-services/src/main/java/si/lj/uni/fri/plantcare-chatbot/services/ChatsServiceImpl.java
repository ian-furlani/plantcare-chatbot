package si.lj.uni.fri.plantcare_chatbot.services;

import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;

import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Message;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import java.util.List;
import java.util.UUID;
import java.time.OffsetDateTime;

import io.smallrye.mutiny.Multi;

@ApplicationScoped
public class ChatsServiceImpl implements ChatsService {
    
    @Inject
    ChatbotAiService chatbot;
    
    private final UUID id1 = UUID.randomUUID();
    private final UUID id2 = UUID.randomUUID();

    @Override
    public List<Chat> getAllChats() {
        return List.of(
            new Chat(
                id1,
                "Chat number 1",
                id1,
                OffsetDateTime.now()
            ),
            new Chat(
                id2,
                "Chat number 2",
                id2,
                OffsetDateTime.now()
            )
        );
    }
    
    @Override
    public Chat getSingleChat(UUID chatId) {
        return new Chat(
                chatId,
                "Chat number 1",
                UUID.randomUUID(),
                OffsetDateTime.now()
            );
    }
    
    @Override
    public Multi<String> createNewChat() {
        return chatbot.sendPrompt("hello");
    }
    
    @Override
    public Multi<String> createNewMessage(UUID chatId, String content) {
        return chatbot.sendPrompt(content);
    }
}
