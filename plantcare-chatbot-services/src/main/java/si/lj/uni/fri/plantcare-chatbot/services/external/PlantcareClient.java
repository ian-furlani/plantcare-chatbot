package si.lj.uni.fri.plantcare_chatbot.services.external;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/v1")
@RegisterRestClient(configKey = "plantcare")
public interface PlantcareClient {
    
    @GET
    @Path("/users/plants/{ownershipId}")
    OwnershipDto getPlantOwnershipData(@PathParam("ownershipId") String ownershipId);
    
    @GET
    @Path("/plants/species/{speciesId}")
    SpeciesDto getPlantSpeciesData(@PathParam("speciesId") String speciesId);
}
