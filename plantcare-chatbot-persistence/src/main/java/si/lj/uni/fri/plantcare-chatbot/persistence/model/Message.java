package si.lj.uni.fri.plantcare_chatbot.persistence.model;

import si.lj.uni.fri.plantcare_chatbot.persistence.jpa.MessageRole;

import java.util.UUID;
import java.time.OffsetDateTime;

public record Message(UUID messageId, UUID chatId, MessageRole role, OffsetDateTime timestamp, String contents) {}
