CREATE TABLE gym_submission (
    id              VARCHAR(50)  PRIMARY KEY,
    google_place_id VARCHAR(255) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    address         VARCHAR(255) NOT NULL,
    status          VARCHAR(255) NOT NULL DEFAULT 'PENDING',
    submitted_by    VARCHAR(50)  NOT NULL,
    reviewed_by     VARCHAR(50),
    gym_id          VARCHAR(50),
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL,

    CONSTRAINT fk_gym_submission_submitted_by
        FOREIGN KEY (submitted_by) REFERENCES users (id),

    CONSTRAINT fk_gym_submission_reviewed_by
        FOREIGN KEY (reviewed_by) REFERENCES users (id),

    CONSTRAINT fk_gym_submission_gym
        FOREIGN KEY (gym_id) REFERENCES gyms (id),

    CONSTRAINT uq_gym_submission_google_place_id
        UNIQUE (google_place_id)
);