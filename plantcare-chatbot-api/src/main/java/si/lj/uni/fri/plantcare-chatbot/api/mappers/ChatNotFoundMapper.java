package si.lj.uni.fri.plantcare_chatbot.api.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.lj.uni.fri.plantcare_chatbot.services.exceptions.ChatNotFoundException;

@Provider
public class ChatNotFoundMapper implements ExceptionMapper<ChatNotFoundException> {
    
    @Override
    public Response toResponse(ChatNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
