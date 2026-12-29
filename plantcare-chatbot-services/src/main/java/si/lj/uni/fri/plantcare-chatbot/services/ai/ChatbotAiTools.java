package si.lj.uni.fri.plantcare_chatbot.services.ai;

import dev.langchain4j.agent.tool.Tool;
import io.quarkiverse.langchain4j.ToolBox;
import dev.langchain4j.invocation.InvocationParameters;
import dev.langchain4j.agent.tool.P;

import jakarta.enterprise.context.ApplicationScoped;

import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaChatDao;
import si.lj.uni.fri.plantcare_chatbot.persistence.model.Chat;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.UUID;
import java.time.OffsetDateTime;


@Singleton
public class ChatbotAiTools {
    
    @Inject
    JpaChatDao chatDao;
    
    @Tool
    public boolean setChatInstanceTitle(
       @P(name = "title",
       required = true) String title,  
       InvocationParameters params) {
        if(title == null) {
            return false;
        }
        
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
