package si.lj.uni.fri.plantcare_chatbot.services.ai;

import dev.langchain4j.invocation.InvocationParameters;
import dev.langchain4j.agent.tool.Tool;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Singleton;
import jakarta.enterprise.context.Dependent;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import si.lj.uni.fri.plantcare_chatbot.services.external.PlantcareClient;
import si.lj.uni.fri.plantcare_chatbot.services.external.OwnershipDto;
import si.lj.uni.fri.plantcare_chatbot.services.external.SpeciesDto;

import jakarta.inject.Inject;
import java.util.Map;
import java.util.HashMap;

@Singleton
public class PlantcareCoreTools {
    
    @Inject
    @RestClient
    PlantcareClient coreClient;
    
    @Tool
    public OwnershipDto getCurrentPageData(InvocationParameters params) {
        String ownershipId = params.get("ownershipId").toString();
        return coreClient.getPlantOwnershipData(authorization(params), ownershipId);
    }
    @Tool
    public SpeciesDto getCurrentPagePlantData(InvocationParameters params) {
        String speciesId = params.get("speciesId").toString();
        return coreClient.getPlantSpeciesData(authorization(params), speciesId);
    }

    /* plantcare-core only answers requests made on behalf of the logged in user */
    private static String authorization(InvocationParameters params) {
        return "Bearer " + params.get("accessToken");
    }
}
