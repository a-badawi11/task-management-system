-- Rebuilds task_management_db from scratch. Drops the existing database first!

DROP DATABASE IF EXISTS task_management_db;

CREATE DATABASE task_management_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE task_management_db;

-- Users are soft-deleted (active flag), never removed, which is why the
-- FKs below RESTRICT instead of cascading.
CREATE TABLE users (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  username   VARCHAR(50)  NOT NULL,
  name       VARCHAR(100) NOT NULL,
  email      VARCHAR(255) NOT NULL,
  password   VARCHAR(72)  NOT NULL COMMENT 'BCrypt hash',
  role       VARCHAR(20)  NOT NULL,
  active     BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_users_username UNIQUE (username),
  CONSTRAINT uq_users_email    UNIQUE (email),
  CONSTRAINT ck_users_role     CHECK (role IN ('ADMIN', 'USER'))
) ENGINE = InnoDB;

CREATE TABLE tasks (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  title       VARCHAR(150) NOT NULL,
  description TEXT         NULL,
  assignee_id BIGINT       NOT NULL,
  status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
  due_date    DATE         NOT NULL,
  created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT fk_tasks_assignee FOREIGN KEY (assignee_id) REFERENCES users (id) ON DELETE RESTRICT,
  CONSTRAINT ck_tasks_status   CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED'))
) ENGINE = InnoDB;

-- The UI filters tasks by status and "My Tasks" fetches by assignee,
-- so both are indexed for faster retrieval.
CREATE INDEX ix_tasks_assignee ON tasks (assignee_id);
CREATE INDEX ix_tasks_status   ON tasks (status);

-- Comments go down with their task, but never with their author.
CREATE TABLE comments (
  id         BIGINT        NOT NULL AUTO_INCREMENT,
  task_id    BIGINT        NOT NULL,
  author_id  BIGINT        NOT NULL,
  content    VARCHAR(1000) NOT NULL,
  created_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT fk_comments_task   FOREIGN KEY (task_id)   REFERENCES tasks (id) ON DELETE CASCADE,
  CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Comments are always read per task, oldest first; this index keeps that lookup fast.
CREATE INDEX ix_comments_task ON comments (task_id, created_at);

-- Append-only audit trail, read newest first.
CREATE TABLE activity_logs (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  actor_id   BIGINT       NOT NULL,
  action     VARCHAR(40)  NOT NULL,
  detail     VARCHAR(500) NOT NULL,
  created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT fk_activity_logs_actor FOREIGN KEY (actor_id) REFERENCES users (id) ON DELETE RESTRICT,
  CONSTRAINT ck_activity_logs_action CHECK (action IN (
    'LOGIN', 'LOGOUT',
    'TASK_CREATED', 'TASK_UPDATED', 'TASK_STATUS_UPDATED', 'TASK_DELETED',
    'USER_CREATED', 'USER_UPDATED', 'USER_DEACTIVATED'
  ))
) ENGINE = InnoDB;

-- The admin activity log is read newest first; indexed so it stays fast as it
-- grows. Write cost is negligible: created_at only ever increases, so index
-- inserts append at the edge of the tree instead of splitting random pages.
CREATE INDEX ix_activity_logs_created ON activity_logs (created_at DESC);

CREATE TABLE refresh_tokens (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  user_id    BIGINT      NOT NULL,
  token_hash CHAR(64)    NOT NULL COMMENT 'SHA-256 hex of the opaque token',
  expires_at DATETIME(6) NOT NULL,
  revoked    BOOLEAN     NOT NULL DEFAULT FALSE,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_refresh_tokens_hash UNIQUE (token_hash),
  CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE INDEX ix_refresh_tokens_user ON refresh_tokens (user_id);
