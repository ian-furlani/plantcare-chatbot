package si.lj.uni.fri.plantcare_chatbot.api.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.lj.uni.fri.plantcare_chatbot.services.exceptions.ChatNotFoundException;

import si.lj.uni.fri.plantcare_chatbot.model.Problem;

@Provider
public class ChatNotFoundMapper implements ExceptionMapper<ChatNotFoundException> {
    
    @Override
    public Response toResponse(ChatNotFoundException exception) {
        Response.Status status = Response.Status.NOT_FOUND;
        return Response
            .status(status)
            .type("application/problem+json")
            .entity(new Problem()
                .status(status.getStatusCode())
                .title(exception.getTitle())
                .detail(exception.getMessage())
            )
            .build();
    }
}
