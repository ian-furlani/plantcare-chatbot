package si.lj.uni.fri.plantcare_chatbot.services.ai;

import dev.langchain4j.service.tool.ToolProvider;
import java.util.function.Supplier;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

@ApplicationScoped
public class ChatbotToolProviderSupplier implements Supplier<ToolProvider> {
    
    @Inject
    ChatbotToolProvider provider;
    
    public ToolProvider get() {
        return provider;
    }
}
