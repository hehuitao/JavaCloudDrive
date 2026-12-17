-- MySQL 8. Run once in an empty development schema.
CREATE TABLE IF NOT EXISTS users (
 user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 username VARCHAR(80) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS folders (
 folder_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 user_id BIGINT NOT NULL, parent_id BIGINT NOT NULL DEFAULT 0,
 folder_name VARCHAR(255) NOT NULL, created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
 deleted BOOLEAN NOT NULL DEFAULT FALSE, deleted_at DATETIME,
 FOREIGN KEY (user_id) REFERENCES users(user_id), INDEX(user_id,parent_id,deleted)
);
CREATE TABLE IF NOT EXISTS files (
 file_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 user_id BIGINT NOT NULL, folder_id BIGINT NOT NULL DEFAULT 0,
 file_name VARCHAR(255) NOT NULL, file_size BIGINT NOT NULL,
 file_type VARCHAR(32), storage_path VARCHAR(512) NOT NULL,
 file_hash VARCHAR(128), upload_time DATETIME DEFAULT CURRENT_TIMESTAMP,
 deleted BOOLEAN NOT NULL DEFAULT FALSE, deleted_at DATETIME,
 FOREIGN KEY (user_id) REFERENCES users(user_id), INDEX(user_id,folder_id,deleted)
);
CREATE TABLE IF NOT EXISTS shares (
 share_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 user_id BIGINT NOT NULL, target_id BIGINT NOT NULL,
 target_type ENUM('FILE','FOLDER') NOT NULL,
 share_token VARCHAR(100) NOT NULL UNIQUE, extract_code CHAR(4) NOT NULL,
 created_at DATETIME DEFAULT CURRENT_TIMESTAMP, expire_at DATETIME,
 access_count BIGINT NOT NULL DEFAULT 0, cancelled BOOLEAN NOT NULL DEFAULT FALSE,
 FOREIGN KEY (user_id) REFERENCES users(user_id)
);
