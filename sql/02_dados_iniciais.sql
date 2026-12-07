-- Execute uma vez sobre um banco recém-criado. Reexecutar adiciona novas cópias dos exemplos.
USE cinemacultural;
START TRANSACTION;

INSERT INTO generos (nome) VALUES
('Ação'), ('Animação'), ('Aventura'), ('Comédia'), ('Documentário'), ('Drama'),
('Fantasia'), ('Ficção científica'), ('Musical'), ('Romance'), ('Suspense'), ('Terror'), ('Outro')
ON DUPLICATE KEY UPDATE nome = generos.nome;

INSERT INTO filmes (titulo, sinopse, ano_lancamento, genero_id)
SELECT 'Central do Brasil', 'Uma escrevedora de cartas ajuda um menino a procurar seu pai.', 1998, id
FROM generos WHERE nome = 'Drama';
SET @central = LAST_INSERT_ID();

INSERT INTO filmes (titulo, sinopse, ano_lancamento, genero_id)
SELECT 'O Menino e o Mundo', 'Um menino viaja à procura do pai e conhece um mundo em transformação.', 2013, id
FROM generos WHERE nome = 'Animação';
SET @menino = LAST_INSERT_ID();

INSERT INTO filmes (titulo, sinopse, ano_lancamento, genero_id)
SELECT 'O Auto da Compadecida', 'Dois amigos usam a esperteza para sobreviver no sertão paraibano.', 2000, id
FROM generos WHERE nome = 'Comédia';

INSERT INTO analises (filme_id, comentario, nota) VALUES
(@central, 'O vínculo entre os personagens cresce ao longo da viagem.', 8),
(@central, 'As atuações dão força aos encontros pelo caminho.', 10),
(@menino, 'As cores e a trilha conduzem a história com poucos diálogos.', 9);

COMMIT;
