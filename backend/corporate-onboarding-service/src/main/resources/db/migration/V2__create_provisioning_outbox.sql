CREATE TABLE corporate_provisioning_outbox (
                                               id CHAR(36) PRIMARY KEY,

                                               application_id CHAR(36) NOT NULL,

                                               corporate_id VARCHAR(64) NOT NULL,

                                               status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                                               attempt_count INT NOT NULL DEFAULT 0,

                                               next_attempt_at TIMESTAMP(6) NULL,

                                               last_error VARCHAR(500) NULL,

                                               created_at TIMESTAMP(6) NOT NULL,

                                               processed_at TIMESTAMP(6) NULL,

                                               CONSTRAINT uq_provisioning_application
                                                   UNIQUE (application_id),

                                               CONSTRAINT fk_provisioning_application
                                                   FOREIGN KEY (application_id)
                                                       REFERENCES onboarding_application(id),

                                               CONSTRAINT ck_provisioning_status
                                                   CHECK (status IN (
                                                                     'PENDING',
                                                                     'PROCESSING',
                                                                     'COMPLETED',
                                                                     'FAILED'
                                                       ))
);