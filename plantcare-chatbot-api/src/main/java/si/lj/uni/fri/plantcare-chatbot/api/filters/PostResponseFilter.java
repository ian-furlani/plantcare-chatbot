package si.lj.uni.fri.plantcare_chatbot.api.filters;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import org.jboss.resteasy.reactive.server.ServerResponseFilter;

import si.lj.uni.fri.plantcare_chatbot.model.Chat;

public class PostResponseFilter {
    @ServerResponseFilter
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        if("POST".equals(request.getMethod()) && response.getEntity() instanceof Chat chat) {
            response.setStatus(201);
            response.getHeaders().putSingle("Location", request.getUriInfo().getAbsolutePathBuilder()
                .path(chat.getId().toString())
                .build());
        }
    }
}   
    
