package si.lj.uni.fri.plantcare_chatbot.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.langchain4j.invocation.InvocationParameters;

import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiTools;
import si.lj.uni.fri.plantcare_chatbot.services.ai.ChatbotAiService;
import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.JpaChatDao;

import java.util.UUID;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
public class ChatsAiToolsTest {
    
    @Mock
    ChatbotAiService chatbot;
    
    @Mock
    JpaChatDao chatDao;
        
    @InjectMocks
    ChatbotAiTools tools;
    
    private final UUID testChatId = UUID.randomUUID();
    private final UUID testUserId = UUID.randomUUID();
    private final InvocationParameters params = InvocationParameters.from(
        Map.of("chatId", testChatId, "userId", testUserId)   
    );
     
    @Test
    void setChatInstanceTitle() {
        
        when(chatDao.setTitle(testChatId, "test", testUserId))
            .thenReturn(true);
        
        boolean res = tools.setChatInstanceTitle("test", params);
        assertTrue(res);
    }
    
}
