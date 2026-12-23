CREATE TABLE app_user (
                          id             CHAR(36)      PRIMARY KEY,
                          email          VARCHAR(150)  NOT NULL,
                          password_hash  VARCHAR(100)  NOT NULL,
                          full_name      VARCHAR(150)  NOT NULL,
                          user_type      VARCHAR(20)   NOT NULL,
                          status         VARCHAR(20)   NOT NULL,
                          created_at     TIMESTAMP(6)  NOT NULL,
                          updated_at     TIMESTAMP(6)  NOT NULL,
                          version        BIGINT        NOT NULL DEFAULT 0,
                          CONSTRAINT uq_app_user_email UNIQUE (email),
                          CONSTRAINT ck_app_user_type   CHECK (user_type IN ('CORPORATE','BANK')),
                          CONSTRAINT ck_app_user_status CHECK (status IN ('ACTIVE','LOCKED','DISABLED'))
);

CREATE TABLE app_role (
                          role_code     VARCHAR(40)   PRIMARY KEY,
                          display_name  VARCHAR(100)  NOT NULL,
                          scope_type    VARCHAR(20)   NOT NULL,
                          description   VARCHAR(255),
                          CONSTRAINT ck_app_role_scope CHECK (scope_type IN ('CORPORATE','BANK'))
);

CREATE TABLE corporate_user (
                                id                 CHAR(36)      PRIMARY KEY,
                                corporate_id       VARCHAR(64)   NOT NULL,
                                user_id            CHAR(36)      NOT NULL,
                                membership_status  VARCHAR(20)   NOT NULL,
                                created_at         TIMESTAMP(6)  NOT NULL,
                                CONSTRAINT uq_corporate_user UNIQUE (corporate_id, user_id),
                                CONSTRAINT fk_corporate_user_user FOREIGN KEY (user_id) REFERENCES app_user(id)
);

CREATE TABLE user_role_assignment (
                                      id              CHAR(36)      PRIMARY KEY,
                                      user_id         CHAR(36)      NOT NULL,
                                      corporate_id    VARCHAR(64)   NULL,
                                      role_code       VARCHAR(40)   NOT NULL,
                                      scope_json      JSON          NULL,
                                      effective_from  DATE          NOT NULL,
                                      effective_to    DATE          NULL,
                                      created_at      TIMESTAMP(6)  NOT NULL,
                                      CONSTRAINT fk_ura_user FOREIGN KEY (user_id)   REFERENCES app_user(id),
                                      CONSTRAINT fk_ura_role FOREIGN KEY (role_code) REFERENCES app_role(role_code),
                                      CONSTRAINT ck_ura_dates CHECK (effective_to IS NULL OR effective_to >= effective_from),
                                      INDEX ix_ura_user (user_id)
);