CREATE TABLE user_swipe (
    id             VARCHAR(50) PRIMARY KEY,
    swiper_id      VARCHAR(50) NOT NULL,
    target_user_id VARCHAR(50) NOT NULL,
    decision       VARCHAR(255) NOT NULL,
    swiped_at      TIMESTAMPTZ NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_user_swipe_pair
        UNIQUE (swiper_id, target_user_id),
    CONSTRAINT fk_user_swipe_swiper
        FOREIGN KEY (swiper_id) REFERENCES users (id),
    CONSTRAINT fk_user_swipe_target
        FOREIGN KEY (target_user_id) REFERENCES users (id),
    CONSTRAINT ck_user_swipe_decision
        CHECK (decision IN ('LIKE', 'PASS')),
    CONSTRAINT ck_user_swipe_no_self
        CHECK (swiper_id <> target_user_id)
);

CREATE INDEX idx_user_swipe_target_user_id
    ON user_swipe (target_user_id);

CREATE TABLE user_match (
    id         VARCHAR(50) PRIMARY KEY,
    user_a_id  VARCHAR(50) NOT NULL,
    user_b_id  VARCHAR(50) NOT NULL,
    matched_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_user_match_pair
        UNIQUE (user_a_id, user_b_id),
    CONSTRAINT fk_user_match_user_a
        FOREIGN KEY (user_a_id) REFERENCES users (id),
    CONSTRAINT fk_user_match_user_b
        FOREIGN KEY (user_b_id) REFERENCES users (id),
    CONSTRAINT ck_user_match_pair_order
        CHECK (user_a_id COLLATE "C" < user_b_id COLLATE "C")
);

CREATE INDEX idx_user_match_user_b_id
    ON user_match (user_b_id);