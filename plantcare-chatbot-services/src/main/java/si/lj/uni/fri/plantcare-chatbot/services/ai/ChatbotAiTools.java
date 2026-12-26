package si.lj.uni.fri.plantcare_chatbot.services.ai;

import dev.langchain4j.agent.tool.Tool;
import io.quarkiverse.langchain4j.ToolBox;
import dev.langchain4j.invocation.InvocationParameters;

import jakarta.enterprise.context.ApplicationScoped;

import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaChatDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;

import jakarta.inject.Inject;

import java.util.UUID;
import java.time.OffsetDateTime;


@ApplicationScoped
public class ChatbotAiTools {
    
    @Inject
    JpaChatDao chatDao;
    
    @Tool
    public boolean setChatInstanceTitle(String title,  InvocationParameters params) {
        UUID chatId = params.get("chatId");
        UUID userId = params.get("userId");
        
        return chatDao.setTitle(chatId, title, userId);
    }
    
    @Tool 
    public String getCurrentDateTime() {
        OffsetDateTime now = OffsetDateTime.now();
        return now.toString();
    }
}
