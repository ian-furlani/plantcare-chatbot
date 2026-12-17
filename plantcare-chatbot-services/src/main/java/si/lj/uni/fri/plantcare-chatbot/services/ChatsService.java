package si.lj.uni.fri.plantcare_chatbot.services;

import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import io.smallrye.mutiny.Multi;

@ApplicationScoped
public class ChatsService {
    
    @Inject
    ChatbotAiService chatbot;
    
    public ChatsService() {}
    
    public Multi<String> sendMessage(String prompt) {
        return chatbot.sendPrompt(prompt);
    }
}
