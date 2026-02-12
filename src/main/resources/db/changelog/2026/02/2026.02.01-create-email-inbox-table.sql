CREATE TABLE IF NOT EXISTS notification_service.email_inbox
(
    id         UUID PRIMARY KEY NOT NULL,
    created_at TIMESTAMP        NOT NULL DEFAULT now(),
    topic      VARCHAR          NOT NULL,
    key        VARCHAR          NOT NULL,
    value      TEXT             NOT NULL,
    processed  BOOLEAN          NOT NULL DEFAULT false,
    attempt    INTEGER          NOT NULL DEFAULT 1,

    CONSTRAINT uq_email_inbox_event UNIQUE (key, value)
);