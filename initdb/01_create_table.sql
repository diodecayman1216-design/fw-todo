CREATE TABLE todos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    detail VARCHAR(255) NULL DEFAULT NULL,
    category VARCHAR(255) COLLATE utf8mb4_0900_bin NOT NULL,
    priority INT NOT NULL DEFAULT 2,
    due_date DATE NULL DEFAULT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at DATETIME NULL DEFAULT NULL,
    deleted_at DATETIME NULL DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CHECK (CHAR_LENGTH(REPLACE(REPLACE(title, ' ', ''), '　', '')) > 0),
    CHECK (category IN ('デザイン', 'マーケティング', 'プログラミング', '資格', '就職活動')),
    CHECK (priority IN (1, 2, 3)),
    CHECK (completed IN (0, 1))
) DEFAULT CHARACTER SET utf8mb4;
