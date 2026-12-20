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
    You are an ai assistant chatbot in an app where users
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
        Create initial greeting message for this chat instance.
        The context of this chat is this: {context}
    """)
    public Multi<String> sendInitialPrompt(String context);
    
    @UserMessage("""
        Based on thiese messages: {prompt}, create a title for this 
        chat instance. It should be shorter than 10 words and 
        be concise.
    """)
    public String createTitle(String prompt);
}
