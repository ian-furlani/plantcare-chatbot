package si.lj.uni.fri.plantcare_chatbot.services.ai;

import dev.langchain4j.invocation.InvocationParameters;
import dev.langchain4j.service.tool.ToolProvider;
import dev.langchain4j.service.tool.ToolService;
import dev.langchain4j.service.tool.ToolProviderRequest;
import dev.langchain4j.service.tool.ToolProviderResult;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

@ApplicationScoped
public class ChatbotToolProvider implements ToolProvider {
    
    @Inject
    PlantcareCoreTools coreTools;
    
    @Inject
    ChatbotAiTools basicTools;
    
    @Override
    public ToolProviderResult provideTools(ToolProviderRequest request) {
        InvocationParameters params = request.invocationParameters();
        var builder = ToolProviderResult.builder();
        
        if(params != null && (params.containsKey("speciesId") || params.containsKey("ownershipId"))) {
            builder.addAll(ToolService.findTools(coreTools));
        }
        
        builder.addAll(ToolService.findTools(basicTools));
        
        return builder.build();
    }
}
