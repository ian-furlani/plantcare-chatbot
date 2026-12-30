package si.lj.uni.fri.plantcare_chatbot.services;

import static org.mockito.Mockito.verify;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.langchain4j.invocation.InvocationParameters;

import si.lj.uni.fri.plantcare_chatbot.services.ai.PlantcareCoreTools;
import si.lj.uni.fri.plantcare_chatbot.services.external.PlantcareClient;

@ExtendWith(MockitoExtension.class)
public class PlantcareCoreToolsTest {

    @Mock
    PlantcareClient coreClient;

    @InjectMocks
    PlantcareCoreTools tools;

    private final UUID ownershipId = UUID.randomUUID();
    private final UUID speciesId = UUID.randomUUID();
    private final InvocationParameters params = InvocationParameters.from(
        Map.of("accessToken", "token", "ownershipId", ownershipId, "speciesId", speciesId)
    );

    @Test
    void forwardsUsersTokenToCore() {
        tools.getCurrentPageData(params);
        tools.getCurrentPagePlantData(params);

        verify(coreClient).getPlantOwnershipData("Bearer token", ownershipId.toString());
        verify(coreClient).getPlantSpeciesData("Bearer token", speciesId.toString());
    }
}
