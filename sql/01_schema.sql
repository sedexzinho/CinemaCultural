CREATE DATABASE IF NOT EXISTS cinemacultural
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE cinemacultural;

CREATE TABLE IF NOT EXISTS generos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(60) NOT NULL UNIQUE,
    CONSTRAINT ck_genero_nome CHECK (CHAR_LENGTH(TRIM(nome)) > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS filmes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(120) NOT NULL,
    sinopse VARCHAR(1500) NOT NULL,
    ano_lancamento SMALLINT UNSIGNED NOT NULL,
    genero_id BIGINT NOT NULL,
    CONSTRAINT ck_filme_titulo CHECK (CHAR_LENGTH(TRIM(titulo)) > 0),
    CONSTRAINT ck_filme_sinopse CHECK (CHAR_LENGTH(TRIM(sinopse)) > 0),
    CONSTRAINT ck_filme_ano CHECK (ano_lancamento >= 1888),
    CONSTRAINT fk_filme_genero FOREIGN KEY (genero_id) REFERENCES generos (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS analises (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    filme_id BIGINT NOT NULL,
    comentario VARCHAR(2000) NOT NULL,
    nota TINYINT UNSIGNED NOT NULL,
    CONSTRAINT ck_analise_comentario CHECK (CHAR_LENGTH(TRIM(comentario)) > 0),
    CONSTRAINT ck_analise_nota CHECK (nota BETWEEN 0 AND 10),
    CONSTRAINT fk_analise_filme FOREIGN KEY (filme_id) REFERENCES filmes (id) ON DELETE CASCADE
) ENGINE=InnoDB;
