package si.lj.uni.fri.plantcare_chatbot.persistence.model;

import si.lj.uni.fri.plantcare_chatbot.persistence.entity.MessageRole;

import java.util.UUID;
import java.time.OffsetDateTime;

public record Message(UUID id, MessageRole role, OffsetDateTime timestamp, String contents) {}
