package si.lj.uni.fri.plantcare_chatbot.persistence.model;

import java.util.UUID;
import java.time.OffsetDateTime;

public record Chat(UUID id, String title, UUID userId, OffsetDateTime timestamp) {}
