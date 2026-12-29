package si.lj.uni.fri.plantcare_chatbot.services.external;

import java.util.UUID;

public record OwnershipDto(
    int wateringInterval, String wateringIntervalUnit, String scientificName, 
    boolean indoor, int drynessCounter, String commonName, String dryness 
) {}
