package si.lj.uni.fri.plantcare_chatbot.api.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.lj.uni.fri.plantcare_chatbot.services.exceptions.MessageIsEmptyException;

import si.lj.uni.fri.plantcare_chatbot.model.Problem;

@Provider
public class MessageIsEmptyMapper implements ExceptionMapper<MessageIsEmptyException> {
    
    @Override
    public Response toResponse(MessageIsEmptyException exception) {
        return Response
            .status(422)
            .type("application/problem+json")
            .entity(new Problem()
                .status(422)
                .title(exception.getTitle())
                .detail(exception.getMessage())
            )
            .build();
    }
}
