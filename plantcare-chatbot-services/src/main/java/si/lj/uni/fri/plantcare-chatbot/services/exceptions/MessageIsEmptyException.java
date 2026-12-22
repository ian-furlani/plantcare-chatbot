package si.lj.uni.fri.plantcare_chatbot.services.exceptions;

public class MessageIsEmptyException extends RuntimeException {
    
    public MessageIsEmptyException() {
        super("Message couldn't be created as the contents were empty.");
    }
    
}
