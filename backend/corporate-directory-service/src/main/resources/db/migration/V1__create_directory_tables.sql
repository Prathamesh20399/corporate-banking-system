CREATE TABLE corporate (
                           id VARCHAR(64) PRIMARY KEY,

                           legal_name VARCHAR(200) NOT NULL,

                           registration_ref VARCHAR(64) NOT NULL,

                           country_code CHAR(2) NOT NULL,

                           status VARCHAR(30) NOT NULL,

                           created_at TIMESTAMP(6) NOT NULL,

                           updated_at TIMESTAMP(6) NOT NULL,

                           version BIGINT NOT NULL DEFAULT 0,

                           CONSTRAINT uq_corporate_registration
                               UNIQUE (registration_ref, country_code),

                           CONSTRAINT ck_corporate_status
                               CHECK (status IN (
                                                 'PENDING_ACTIVATION',
                                                 'ACTIVE',
                                                 'SUSPENDED',
                                                 'INACTIVE'
                                   ))
);




CREATE TABLE corporate_entity (
                                  id CHAR(36) PRIMARY KEY,

                                  corporate_id VARCHAR(64) NOT NULL,

                                  parent_entity_id CHAR(36),

                                  entity_name VARCHAR(200) NOT NULL,

                                  entity_type VARCHAR(40) NOT NULL,

                                  status VARCHAR(30) NOT NULL,

                                  created_at TIMESTAMP(6) NOT NULL,

                                  CONSTRAINT fk_entity_corporate
                                      FOREIGN KEY (corporate_id)
                                          REFERENCES corporate(id),

                                  CONSTRAINT fk_entity_parent
                                      FOREIGN KEY (parent_entity_id)
                                          REFERENCES corporate_entity(id)
);




CREATE TABLE corporate_contact (
                                   id CHAR(36) PRIMARY KEY,

                                   corporate_id VARCHAR(64) NOT NULL,

                                   contact_name VARCHAR(150) NOT NULL,

                                   email VARCHAR(150),

                                   phone VARCHAR(30),

                                   contact_type VARCHAR(40) NOT NULL,

                                   created_at TIMESTAMP(6) NOT NULL,

                                   CONSTRAINT fk_contact_corporate
                                       FOREIGN KEY (corporate_id)
                                           REFERENCES corporate(id)
);