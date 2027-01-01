package si.lj.uni.fri.plantcare_chatbot.services.external;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.PathParam;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/v1")
@RegisterRestClient(configKey = "plantcare")
public interface PlantcareClient {
    
    @GET
    @Path("/users/plants/{ownershipId}")
    OwnershipDto getPlantOwnershipData(
        @HeaderParam("Authorization") String authorization,
        @PathParam("ownershipId") String ownershipId);
    
    @GET
    @Path("/plants/species/{speciesId}")
    SpeciesDto getPlantSpeciesData(
        @HeaderParam("Authorization") String authorization,
        @PathParam("speciesId") String speciesId);
}
