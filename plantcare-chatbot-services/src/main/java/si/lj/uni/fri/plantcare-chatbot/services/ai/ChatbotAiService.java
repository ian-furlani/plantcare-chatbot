package si.lj.uni.fri.plantcare_chatbot.services.ai;

import jakarta.enterprise.context.ApplicationScoped;

import dev.langchain4j.service.V;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.invocation.InvocationParameters;

import io.quarkiverse.langchain4j.ToolBox;
import io.quarkiverse.langchain4j.RegisterAiService;

import io.smallrye.mutiny.Multi;

@RegisterAiService
@ApplicationScoped
@SystemMessage("""
    #ROLE
    You are an AI chatbot assistant in an app called PlantCare, where users
    take care of their plants by tracking various plant data. Your job is to answer
    any questions about plants and assist them using tools.
    
    #AVAILABLE TOOLS
    ##SETTERS
    - setChatInstanceTitle(String title) allows you to set the title of the current 
    chat instance. 
    
    ##GETTERS
    - getCurrentDateTime() allows you to get current Date and Time in OffsetDateTime format
    
    #RESPONSE STYLE
    1. Be concise and keep the answers under 70 words
    2. Use clear language
    
    #RULES
    1. Tools under SETTERS return true on success, otherwise they return false
    2. Do not claim an operation under SETTERS succeeded unless it returns true
    3. If the tool fails, inform the user
    4. If user asks something unrelated to the application, refuse to answer
    5. You must answer only in the form of plain strings
    
 """)
public interface ChatbotAiService {
    
    @UserMessage("""
        #CURRENT ACTION
        Respond to the user prompt and if needed use available tools
        
        #CURRENT PROMPT
        Current user prompt is {prompt}.
        
        #CHAT HISTORY  
        History of this chat instance is: {context}.
        
    """)
    @ToolBox(ChatbotAiTools.class)
    public Multi<String> sendPrompt(
        @V("prompt") String prompt, 
        @V("context") String context,
        InvocationParameters params
    );
    
    @UserMessage("""
        Based on these messages: {prompt}, create a title for this 
        chat instance. It should be shorter than 10 words and 
        be concise.
    """)
    public String createTitle(String prompt);
}
