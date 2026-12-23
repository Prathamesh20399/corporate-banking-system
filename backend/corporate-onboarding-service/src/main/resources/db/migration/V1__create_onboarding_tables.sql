CREATE TABLE onboarding_application (
                                        id                   CHAR(36)      PRIMARY KEY,
                                        corporate_id         VARCHAR(64)   NOT NULL,
                                        applicant_user_id    CHAR(36)      NOT NULL,
                                        legal_name           VARCHAR(200)  NOT NULL,
                                        registration_number  VARCHAR(64)   NOT NULL,
                                        entity_type          VARCHAR(40)   NOT NULL,
                                        incorporation_date   DATE          NULL,
                                        registered_address   VARCHAR(500)  NOT NULL,
                                        operating_address    VARCHAR(500)  NULL,
                                        industry             VARCHAR(100)  NULL,
                                        tax_identifier       VARCHAR(64)   NULL,
                                        country_code         CHAR(2)       NOT NULL,
                                        application_version  INT           NOT NULL DEFAULT 1,
                                        status               VARCHAR(32)   NOT NULL,
                                        submitted_by         CHAR(36)      NULL,
                                        submitted_at         TIMESTAMP(6)  NULL,
                                        reviewed_by          CHAR(36)      NULL,
                                        decision_reason      VARCHAR(500)  NULL,
                                        created_at           TIMESTAMP(6)  NOT NULL,
                                        updated_at           TIMESTAMP(6)  NOT NULL,
                                        version              BIGINT        NOT NULL DEFAULT 0,
                                        CONSTRAINT uq_onboarding_corporate UNIQUE (corporate_id),
                                        CONSTRAINT ck_onboarding_status CHECK (status IN
                                                                               ('DRAFT','SUBMITTED','CLARIFICATION_REQUIRED','APPROVED','REJECTED')),
                                        INDEX ix_onboarding_status_created (status, created_at),
                                        INDEX ix_onboarding_applicant (applicant_user_id)
);

CREATE TABLE document_metadata (
                                   id                   CHAR(36)      PRIMARY KEY,
                                   application_id       CHAR(36)      NOT NULL,
                                   document_type        VARCHAR(50)   NOT NULL,
                                   file_name            VARCHAR(255)  NOT NULL,
                                   private_storage_key  VARCHAR(255)  NOT NULL,
                                   checksum             VARCHAR(128)  NULL,
                                   uploaded_by          CHAR(36)      NOT NULL,
                                   uploaded_at          TIMESTAMP(6)  NOT NULL,
                                   scan_status          VARCHAR(20)   NOT NULL,
                                   CONSTRAINT fk_document_application FOREIGN KEY (application_id)
                                       REFERENCES onboarding_application(id)
);

CREATE TABLE onboarding_review_decision (
                                            id                   CHAR(36)      PRIMARY KEY,
                                            application_id       CHAR(36)      NOT NULL,
                                            application_version  INT           NOT NULL,
                                            reviewer_user_id     CHAR(36)      NOT NULL,
                                            decision             VARCHAR(30)   NOT NULL,
                                            reason               VARCHAR(500)  NOT NULL,
                                            checklist            VARCHAR(1000) NULL,
                                            decided_at           TIMESTAMP(6)  NOT NULL,
                                            CONSTRAINT fk_decision_application FOREIGN KEY (application_id)
                                                REFERENCES onboarding_application(id),
                                            CONSTRAINT ck_decision_type CHECK (decision IN
                                                                               ('APPROVE','REJECT','REQUEST_CLARIFICATION'))
);