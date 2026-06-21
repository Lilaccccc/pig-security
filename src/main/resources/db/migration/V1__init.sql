CREATE TABLE IF NOT EXISTS "account" (
  "id" BIGSERIAL NOT NULL PRIMARY KEY,
  "user_id" BIGINT NULL,
  "client_id" BIGINT NULL,
  "account" TEXT NULL,
  "password" TEXT NULL,
  "refresh_token" TEXT NULL,
  "created_at" TIMESTAMP NULL,
  "updated_at" TIMESTAMP NULL,
  "deleted_at" TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS "client" (
  "id" BIGSERIAL NOT NULL PRIMARY KEY,
  "client_id" varchar(100) NULL,
  "client_secret" varchar(200) NULL,
  "name" varchar(50) NULL,
  "redirect_url" varchar(100) NULL,
  "sign_in_url" varchar(100) NULL,
  "sign_up_url" varchar(100) NULL,
  "created_at" TIMESTAMP NULL,
  "updated_at" TIMESTAMP NULL,
  "deleted_at" TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS "user" (
  "id" BIGSERIAL NOT NULL PRIMARY KEY,
  "name" varchar(50) NULL,
  "phone" varchar(20) NULL,
  "email" varchar(254) NULL,
  "created_at" TIMESTAMP NULL,
  "updated_at" TIMESTAMP NULL,
  "deleted_at" TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS "callback_log" (
  "id" BIGSERIAL NOT NULL PRIMARY KEY,
  "trace_id" BIGINT NOT NULL,
  "callback_type" INTEGER NOT NULL,
  "name" varchar(100) NOT NULL,
  "request_url" varchar(512) NOT NULL,
  "request_body" TEXT NOT NULL,
  "result" BOOLEAN NOT NULL,
  "msg" JSON NULL,
  "created_at" TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS "certificate" (
  "id" BIGSERIAL NOT NULL PRIMARY KEY,
  "client_id" BIGINT NULL,
  "cert_type" int4 NULL,
  "context" TEXT NULL,
  "name" varchar(20) NULL,
  "memo" varchar(50) NULL,
  "created_at" TIMESTAMP NULL,
  "updated_at" TIMESTAMP NULL,
  "deleted_at" TIMESTAMP NULL
);