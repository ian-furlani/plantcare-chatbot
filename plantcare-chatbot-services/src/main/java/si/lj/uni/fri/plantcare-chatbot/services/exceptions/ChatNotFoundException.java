package si.lj.uni.fri.plantcare_chatbot.services.exceptions;

import java.util.UUID;

public class ChatNotFoundException extends RuntimeException {
    private String title;
    
    public ChatNotFoundException(UUID id) {
        super("Chat with id " + id.toString() + " not found.");
        
        title = "Chat not found";
        
    }
    
    public String getTitle() {
        return title;
    }
}
