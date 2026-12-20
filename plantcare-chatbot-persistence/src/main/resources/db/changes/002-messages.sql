--liquibase formatted sql

--changeset ekipa01:3
ALTER TABLE messages (
    RENAME COLUMN chat_id TO chat
);
