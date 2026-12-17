package si.uni.lj.fri.plantcare_chatbot.api;

import si.uni.lj.fri.plantcare_chatbot.model.Chat;
import si.uni.lj.fri.plantcare_chatbot.model.Message;

import si.lj.uni.fri.plantcare_chatbot.services.ChatsService;

import jakarta.inject.Inject;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public class ChatsResource implements ChatsApi {
    
    @Inject
    ChatsService chats;

    private final UUID id1 = UUID.randomUUID();
    private final UUID id2 = UUID.randomUUID();

    private Message createMessage(UUID messageId, UUID chatId,
                                  String content, String timestamp) {
        Message message = new Message(messageId, chatId);
        
        String response = chats.sendMessage(content);
        
        message.setContent(response);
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
    public Chat createNewChat(Message message) {
        return createChat(
            UUID.randomUUID(),
            List.of(message),
            "Chat number 3"
        );
    }

    @Override
    public Message createNewMessage(UUID chatId, Message message) {
        return message;
    }

    @Override
    public List<Chat> getAllChats() {
        return List.of(
            createChat(
                id1,
                List.of(
                    createMessage(
                        UUID.randomUUID(), id1,
                        "Hello", "2026-12-12T15:30:00+01:00"
                    ),
                    createMessage(
                        UUID.randomUUID(), id1,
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
                        UUID.randomUUID(), id2,
                        "Give me data!", "2026-12-12T15:35:00+01:00"
                    ),
                    createMessage(
                        UUID.randomUUID(), id2,
                        "OK", "2026-12-12T15:35:04+01:00"
                    )
                ),
                "Chat number 2"
            )
        );
    }

    @Override
    public Chat getSingleChat(UUID chatId) {
        return getAllChats().stream()
            .filter(chat -> chat.getId().equals(chatId))
            .findFirst()
            .orElse(null);
    }
}
