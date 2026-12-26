package si.lj.uni.fri.plantcare_chatbot.services.exceptions;

public class MessageIsEmptyException extends RuntimeException {
    private String title;
    
    public MessageIsEmptyException() {
        super("Message couldn't be created as the contents were empty.");
        title = "Message contents empty";
    }
    
    public String getTitle() {
        return title;
    }
}
