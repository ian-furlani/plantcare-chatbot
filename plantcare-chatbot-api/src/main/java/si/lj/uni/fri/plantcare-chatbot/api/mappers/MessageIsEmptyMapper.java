package si.lj.uni.fri.plantcare_chatbot.api.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.lj.uni.fri.plantcare_chatbot.services.exceptions.MessageIsEmptyException;

@Provider
public class MessageIsEmptyMapper implements ExceptionMapper<MessageIsEmptyException> {
    
    @Override
    public Response toResponse(MessageIsEmptyException exception) {
        return Response.status(422).build();
    }
}
