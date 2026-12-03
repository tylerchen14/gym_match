CREATE TABLE chat_message (
    id         VARCHAR(50) PRIMARY KEY,
    match_id   VARCHAR(50) NOT NULL,
    sender_id  VARCHAR(50) NOT NULL,
    content    VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_chat_message_match
        FOREIGN KEY (match_id) REFERENCES user_match (id),

    CONSTRAINT fk_chat_message_sender
        FOREIGN KEY (sender_id) REFERENCES users (id)
);

CREATE INDEX idx_chat_message_match_created_at_id
    ON chat_message (match_id, created_at DESC, id DESC);