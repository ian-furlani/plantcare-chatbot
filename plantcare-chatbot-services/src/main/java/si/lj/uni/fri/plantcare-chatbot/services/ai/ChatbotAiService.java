package si.lj.uni.fri.plantcare_chatbot.services.ai;

import jakarta.enterprise.context.ApplicationScoped;

import dev.langchain4j.service.V;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

import io.quarkiverse.langchain4j.RegisterAiService;

import io.smallrye.mutiny.Multi;

@RegisterAiService
@ApplicationScoped
@SystemMessage("""
    You are an AI assistant chatbot in an app called PlantCare where users
    take care of plants. You may answer only to questions
    related to plants. Keep the answers under 100 words.
 """)
public interface ChatbotAiService {
    
    @UserMessage("""
        Current message is {prompt}.  
        Context of this chat instance is: {context}.
    """)
    public Multi<String> sendPrompt(
        @V("prompt") String prompt, @V("context") String context
    );
    
    @UserMessage("""
        Based on these messages: {prompt}, create a title for this 
        chat instance. It should be shorter than 10 words and 
        be concise.
    """)
    public String createTitle(String prompt);
}
