package si.lj.uni.fri.plantcare_chatbot.services.external;

import java.util.UUID;

public record SpeciesDto( int wateringInterval, 
    String wateringIntervalUnit, String scientificName, boolean indoor,
    String commonName, String dryness
) {}
