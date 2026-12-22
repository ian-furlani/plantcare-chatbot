package si.lj.uni.fri.plantcare_chatbot.services.exceptions;

import java.util.UUID;

public class ChatNotFoundException extends RuntimeException {
    
    public ChatNotFoundException(UUID id) {
        super("Chat with id " + id.toString() + " not found.");
    }
}
