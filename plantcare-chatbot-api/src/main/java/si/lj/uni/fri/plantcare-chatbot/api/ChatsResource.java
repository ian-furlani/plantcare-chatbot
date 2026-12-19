package si.lj.uni.fri.plantcare_chatbot.api;

import si.lj.uni.fri.plantcare_chatbot.model.Chat;
import si.lj.uni.fri.plantcare_chatbot.model.Message;
import si.lj.uni.fri.plantcare_chatbot.model.NewMessage;

//~ import si.lj.uni.fri.plantcare_chatbot.services.ChatsService;
import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;

import jakarta.inject.Inject;

import io.smallrye.mutiny.Multi;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ChatsResource implements ChatsApi {
    
    //~ @Inject
    //~ ChatsService chats;
    
    // used only for testing purposes. This class will be called
    // through ChatsService methods
    @Inject
    ChatbotAiService chatbotTest;

    private final UUID id1 = UUID.randomUUID();
    private final UUID id2 = UUID.randomUUID();

    private Message createMessage(UUID messageId,
                                  String content, String timestamp) {
        Message message = new Message();
        message.setId(messageId);
        message.setContent(content);
        message.setTimestamp(OffsetDateTime.parse(timestamp));
        return message;
    }

    private Chat createChat(UUID id, List<Message> messages, String name) {
        Chat chat = new Chat(id);
        chat.setMessages(messages);
        chat.setTitle(name);
        return chat;
    }

    @Override
    public Multi<String> createNewChat(UUID userId) {
        return chatbotTest.sendPrompt("hello");
    }

    @Override
    public Multi<String> createNewMessage(UUID chatId, NewMessage msg) {
        return chatbotTest.sendPrompt(msg.getContent());
    }

    @Override
    public List<Chat> getAllChats() {
        return List.of(
            createChat(
                id1,
                List.of(
                    createMessage(
                        UUID.randomUUID(), 
                        "Hello", "2026-12-12T15:30:00+01:00"
                    ),
                    createMessage(
                        UUID.randomUUID(), 
                        "Hello, how can I help you?",
                        "2026-12-12T15:30:02+01:00"
                    )
                ),
                "Chat number 1"
            ),
            createChat(
                id2,
                List.of(
                    createMessage(
                        UUID.randomUUID(), 
                        "Give me data!", "2026-12-12T15:35:00+01:00"
                    ),
                    createMessage(
                        UUID.randomUUID(),
                        "OK", "2026-12-12T15:35:04+01:00"
                    )
                ),
                "Chat number 2"
            )
        );
    }

    @Override
    public Chat getSingleChat(UUID chatId) {
        return createChat(
                id2,
                List.of(
                    createMessage(
                        UUID.randomUUID(), 
                        "Give me data!", "2026-12-12T15:35:00+01:00"
                    ),
                    createMessage(
                        UUID.randomUUID(),
                        "OK", "2026-12-12T15:35:04+01:00"
                    )
                ),
                "Chat number 2"
            );
    }
}
