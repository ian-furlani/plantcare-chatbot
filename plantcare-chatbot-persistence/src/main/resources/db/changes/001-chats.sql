--liquibase formatted sql

--changeset ekipa01:1
CREATE TABLE chats (
    id UUID PRIMARY KEY,
    title VARCHAR(127),
    user_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

--changeset ekipa01:2
CREATE TABLE messages(
    id UUID PRIMARY KEY,
    sender_role VARCHAR(127) NOT NULL,
    chat_id UUID REFERENCES chats(id) ON DELETE CASCADE NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    contents TEXT NOT NULL
);
