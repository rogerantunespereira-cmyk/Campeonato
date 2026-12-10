
-- PROJETO CAMPEONATO DE FUTEBOL
-- A ideia é:

-- 5 equipes
-- 10 rodadas
-- 20 partidas
-- 8 partidas por equipe
-- Turno e returno




-- 1. CRIAÇÃO DO BANCO DE DADOS

CREATE DATABASE IF NOT EXISTS campeonato
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE campeonato;

SET NAMES utf8mb4;


SET @data_primeira_rodada = '2027-01-10 16:00:00';


-- 2. TABELA CAMPEONATO

CREATE TABLE IF NOT EXISTS campeonato (

    id_campeonato INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(150) NOT NULL,

    ano INT NOT NULL,

    formato VARCHAR(50) NOT NULL DEFAULT 'PONTOS_CORRIDOS',

    status VARCHAR(30) NOT NULL DEFAULT 'NAO_INICIADO',

    data_inicio DATE,

    data_fim DATE

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 3. TABELA TECNICOS

CREATE TABLE IF NOT EXISTS tecnicos (

    id_tecnico INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(120) NOT NULL,

    nacionalidade VARCHAR(80)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 4. TABELA ESTADIOS

CREATE TABLE IF NOT EXISTS estadios (

    id_estadio INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(150) NOT NULL,

    cidade VARCHAR(100) NOT NULL,

    capacidade INT

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 5. TABELA PATROCINADORES

CREATE TABLE IF NOT EXISTS patrocinadores (

    id_patrocinador INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(150) NOT NULL,

    segmento VARCHAR(100)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 6. TABELA EMISSORAS

CREATE TABLE IF NOT EXISTS emissoras (

    id_emissora INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(150) NOT NULL,

    tipo_transmissao VARCHAR(80)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 7. TABELA TIMES

CREATE TABLE IF NOT EXISTS times (

    id_time INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(120) NOT NULL,

    sigla VARCHAR(10) NOT NULL,

    cidade VARCHAR(100),

    id_campeonato INT NOT NULL,

    id_tecnico INT UNIQUE,

    id_estadio INT,

    CONSTRAINT uq_time_sigla UNIQUE (sigla),

    CONSTRAINT fk_time_campeonato
        FOREIGN KEY (id_campeonato)
        REFERENCES campeonato(id_campeonato),

    CONSTRAINT fk_time_tecnico
        FOREIGN KEY (id_tecnico)
        REFERENCES tecnicos(id_tecnico),

    CONSTRAINT fk_time_estadio
        FOREIGN KEY (id_estadio)
        REFERENCES estadios(id_estadio)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 8. TABELA JOGADORES

CREATE TABLE IF NOT EXISTS jogadores (

    id_jogador INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(120) NOT NULL,

    data_nascimento DATE NOT NULL,

    posicao VARCHAR(50) NOT NULL,

    numero_camisa INT NOT NULL,

    id_time INT NOT NULL,

    CONSTRAINT uq_jogador_camisa
        UNIQUE (id_time, numero_camisa),

    CONSTRAINT fk_jogador_time
        FOREIGN KEY (id_time)
        REFERENCES times(id_time)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 9. TABELA PARTIDAS

CREATE TABLE IF NOT EXISTS partidas (

    id_partida INT AUTO_INCREMENT PRIMARY KEY,

    rodada INT NOT NULL,

    data_hora DATETIME NOT NULL,

    gols_mandante INT,

    gols_visitante INT,

    status VARCHAR(30) NOT NULL DEFAULT 'AGENDADA',

    id_campeonato INT NOT NULL,

    id_time_mandante INT NOT NULL,

    id_time_visitante INT NOT NULL,

    id_estadio INT NOT NULL,

    CONSTRAINT fk_partida_campeonato
        FOREIGN KEY (id_campeonato)
        REFERENCES campeonato(id_campeonato),

    CONSTRAINT fk_partida_mandante
        FOREIGN KEY (id_time_mandante)
        REFERENCES times(id_time),

    CONSTRAINT fk_partida_visitante
        FOREIGN KEY (id_time_visitante)
        REFERENCES times(id_time),

    CONSTRAINT fk_partida_estadio
        FOREIGN KEY (id_estadio)
        REFERENCES estadios(id_estadio)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 10. TABELA GOLS

CREATE TABLE IF NOT EXISTS gols (

    id_gol INT AUTO_INCREMENT PRIMARY KEY,

    minuto INT NOT NULL,

    acrescimos INT,

    gol_contra BOOLEAN NOT NULL DEFAULT FALSE,

    id_jogador INT NOT NULL,

    id_partida INT NOT NULL,

    CONSTRAINT fk_gol_jogador
        FOREIGN KEY (id_jogador)
        REFERENCES jogadores(id_jogador),

    CONSTRAINT fk_gol_partida
        FOREIGN KEY (id_partida)
        REFERENCES partidas(id_partida)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 11. TABELA PATROCINIOS

CREATE TABLE IF NOT EXISTS patrocinios (

    id_patrocinio INT AUTO_INCREMENT PRIMARY KEY,

    valor_contrato DECIMAL(12,2) NOT NULL,

    data_inicio DATE NOT NULL,

    data_fim DATE,

    id_time INT NOT NULL,

    id_patrocinador INT NOT NULL,

    CONSTRAINT fk_patrocinio_time
        FOREIGN KEY (id_time)
        REFERENCES times(id_time),

    CONSTRAINT fk_patrocinio_patrocinador
        FOREIGN KEY (id_patrocinador)
        REFERENCES patrocinadores(id_patrocinador)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 12. TABELA TRANSMISSOES

CREATE TABLE IF NOT EXISTS transmissoes (

    id_transmissao INT AUTO_INCREMENT PRIMARY KEY,

    link_transmissao VARCHAR(500),

    id_partida INT NOT NULL,

    id_emissora INT NOT NULL,

    CONSTRAINT uq_partida_emissora
        UNIQUE (id_partida, id_emissora),

    CONSTRAINT fk_transmissao_partida
        FOREIGN KEY (id_partida)
        REFERENCES partidas(id_partida),

    CONSTRAINT fk_transmissao_emissora
        FOREIGN KEY (id_emissora)
        REFERENCES emissoras(id_emissora)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 13. TABELA USUARIOS

CREATE TABLE IF NOT EXISTS usuarios (

    id_usuario INT AUTO_INCREMENT PRIMARY KEY,

    nome VARCHAR(120) NOT NULL,

    email VARCHAR(180) NOT NULL UNIQUE,

    senha_hash VARCHAR(255) NOT NULL,

    perfil VARCHAR(30) NOT NULL DEFAULT 'USUARIO',

    data_cadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    id_time_coracao INT,

    CONSTRAINT fk_usuario_time
        FOREIGN KEY (id_time_coracao)
        REFERENCES times(id_time)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 14. TABELA NOTICIAS

CREATE TABLE IF NOT EXISTS noticias (

    id_noticia INT AUTO_INCREMENT PRIMARY KEY,

    titulo VARCHAR(180) NOT NULL,

    resumo VARCHAR(300),

    conteudo TEXT NOT NULL,

    imagem_url VARCHAR(500),

    fonte_url VARCHAR(500),

    data_publicacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    publicada BOOLEAN NOT NULL DEFAULT TRUE,

    id_time INT,

    CONSTRAINT fk_noticias_time
        FOREIGN KEY (id_time)
        REFERENCES times(id_time)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 15. INSERT DO CAMPEONATO

INSERT INTO campeonato (

    id_campeonato,
    nome,
    ano,
    formato,
    status,
    data_inicio,
    data_fim

) VALUES (

    1,
    'Campeonato dos Cinco Clubes',
    YEAR(@data_primeira_rodada),
    'PONTOS_CORRIDOS',
    'NAO_INICIADO',
    DATE(@data_primeira_rodada),
    DATE_ADD(DATE(@data_primeira_rodada), INTERVAL 9 WEEK)

);


-- 16. INSERT DOS ESTADIOS

INSERT INTO estadios (

    id_estadio,
    nome,
    cidade,
    capacidade

) VALUES

(1, 'Maracanã', 'Rio de Janeiro', NULL),

(2, 'Neo Química Arena', 'São Paulo', NULL),

(3, 'Allianz Parque', 'São Paulo', NULL),

(4, 'Arena Joinville', 'Joinville', NULL),

(5, 'Mineirão', 'Belo Horizonte', NULL);


-- 17. INSERT DOS CINCO TIMES

INSERT INTO times (

    id_time,
    nome,
    sigla,
    cidade,
    id_campeonato,
    id_tecnico,
    id_estadio

) VALUES

(1, 'Flamengo', 'FLA', 'Rio de Janeiro', 1, NULL, 1),

(2, 'Corinthians', 'COR', 'São Paulo', 1, NULL, 2),

(3, 'Palmeiras', 'PAL', 'São Paulo', 1, NULL, 3),

(4, 'Joinville Esporte Clube', 'JEC', 'Joinville', 1, NULL, 4),

(5, 'Cruzeiro', 'CRU', 'Belo Horizonte', 1, NULL, 5);


--18. INSERT DOS TECNICOS

INSERT INTO tecnicos (
    id_tecnico,
    nome,
    nacionalidade
) VALUES

(1, 'Tecnico a definir - Flamengo', 'A definir'),

(2, 'Clarence Seedorf', 'Holandesa'),

(3, 'Abel Ferreira', 'Portuguesa'),

(4, 'Tecnico a definir - JEC', 'A definir'),

(5, 'Artur Jorge', 'Portuguesa');


--19. INSERT DOS JOGADORES VINCULADOS AOS TIMES POR ID

INSERT INTO jogadores (
    id_jogador,
    nome,
    data_nascimento,
    posicao,
    numero_camisa,
    id_time
) VALUES

-- FLAMENGO - ID 1

(1, 'Agustin Rossi', '1995-08-21',
 'Goleiro', 1, 1),

(2, 'Leo Ortiz', '1996-01-03',
 'Zagueiro', 3, 1),

(3, 'Erick Pulgar', '1994-01-15',
 'Volante', 5, 1),

(4, 'De Arrascaeta', '1994-06-01',
 'Meio-campista', 10, 1),

(5, 'Pedro', '1997-06-20',
 'Atacante', 9, 1),


-- CORINTHIANS - ID 2

(6, 'Hugo Souza', '1999-01-31',
 'Goleiro', 1, 2),

(7, 'Matheuzinho', '2000-09-08',
 'Lateral-direito', 2, 2),

(8, 'Breno Bidon', '2005-02-20',
 'Meio-campista', 7, 2),

(9, 'Memphis Depay', '1994-02-13',
 'Atacante', 10, 2),

(10, 'Yuri Alberto', '2001-03-18',
 'Atacante', 9, 2),


-- PALMEIRAS - ID 3

(11, 'Carlos Miguel', '1998-10-09',
 'Goleiro', 1, 3),

(12, 'Gustavo Gomez', '1993-05-06',
 'Zagueiro', 15, 3),

(13, 'Andreas Pereira', '1996-01-01',
 'Meio-campista', 8, 3),

(14, 'Vitor Roque', '2005-02-28',
 'Atacante', 9, 3),

(15, 'Jhon Arias', '1997-09-21',
 'Atacante', 11, 3),


-- JEC - ID 4

(16, 'Gutieri Tomelin', '1991-06-29',
 'Zagueiro', 4, 4),

(17, 'Alyson Santos Rodrigues', '2004-03-30',
 'Volante', 23, 4),

(18, 'Vitao', '2003-07-06',
 'Zagueiro', 3, 4),

(19, 'Gabriel Terra', '1997-04-05',
 'Meio-campista', 10, 4),

(20, 'Erick Crispim', '2006-01-07',
 'Volante', 21, 4),


-- CRUZEIRO - ID 5

(21, 'Cassio', '1987-06-06',
 'Goleiro', 1, 5),

(22, 'Fabricio Bruno', '1996-02-12',
 'Zagueiro', 15, 5),

(23, 'Lucas Romero', '1994-04-18',
 'Volante', 29, 5),

(24, 'Matheus Pereira', '1996-05-05',
 'Meio-campista', 10, 5),

(25, 'Kaio Jorge', '2002-01-24',
 'Atacante', 19, 5);





-- 20. INSERT DAS 20 PARTIDAS

-- Cada rodada será duas partidas
-- As rodadas vão ocorrer com o intervalo de uma semana
-- O segundo jogo de cada rodada começará três horas depois do primeiro jogo


INSERT INTO partidas (

    id_partida,
    rodada,
    data_hora,
    gols_mandante,
    gols_visitante,
    status,
    id_campeonato,
    id_time_mandante,
    id_time_visitante,
    id_estadio

) VALUES


-- RODADA 1

(1, 1, @data_primeira_rodada,
 NULL, NULL, 'AGENDADA', 1, 2, 5, 2),

(2, 1, DATE_ADD(@data_primeira_rodada, INTERVAL 3 HOUR),
 NULL, NULL, 'AGENDADA', 1, 3, 4, 3),


-- RODADA 2

(3, 2, DATE_ADD(@data_primeira_rodada, INTERVAL 1 WEEK),
 NULL, NULL, 'AGENDADA', 1, 1, 5, 1),

(4, 2, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 1 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 2, 3, 2),


-- RODADA 3

(5, 3, DATE_ADD(@data_primeira_rodada, INTERVAL 2 WEEK),
 NULL, NULL, 'AGENDADA', 1, 1, 4, 1),

(6, 3, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 2 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 5, 3, 5),


-- RODADA 4

(7, 4, DATE_ADD(@data_primeira_rodada, INTERVAL 3 WEEK),
 NULL, NULL, 'AGENDADA', 1, 1, 3, 1),

(8, 4, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 3 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 4, 2, 4),


-- RODADA 5

(9, 5, DATE_ADD(@data_primeira_rodada, INTERVAL 4 WEEK),
 NULL, NULL, 'AGENDADA', 1, 1, 2, 1),

(10, 5, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 4 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 4, 5, 4),


-- RODADA 6

(11, 6, DATE_ADD(@data_primeira_rodada, INTERVAL 5 WEEK),
 NULL, NULL, 'AGENDADA', 1, 5, 2, 5),

(12, 6, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 5 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 4, 3, 4),


-- RODADA 7

(13, 7, DATE_ADD(@data_primeira_rodada, INTERVAL 6 WEEK),
 NULL, NULL, 'AGENDADA', 1, 5, 1, 5),

(14, 7, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 6 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 3, 2, 3),


-- RODADA 8

(15, 8, DATE_ADD(@data_primeira_rodada, INTERVAL 7 WEEK),
 NULL, NULL, 'AGENDADA', 1, 4, 1, 4),

(16, 8, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 7 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 3, 5, 3),


-- RODADA 9

(17, 9, DATE_ADD(@data_primeira_rodada, INTERVAL 8 WEEK),
 NULL, NULL, 'AGENDADA', 1, 3, 1, 3),

(18, 9, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 8 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 2, 4, 2),


-- RODADA 10

(19, 10, DATE_ADD(@data_primeira_rodada, INTERVAL 9 WEEK),
 NULL, NULL, 'AGENDADA', 1, 2, 1, 2),

(20, 10, DATE_ADD(
    DATE_ADD(@data_primeira_rodada, INTERVAL 9 WEEK),
    INTERVAL 3 HOUR
),
 NULL, NULL, 'AGENDADA', 1, 5, 4, 5);


-- 21. INSERT DA NOTICIA INICIAL

INSERT INTO noticias (

    titulo,
    resumo,
    conteudo,
    imagem_url,
    fonte_url,
    data_publicacao,
    publicada,
    id_time

) VALUES (

    'Campeonato dos Cinco Clubes',

    'Conheça a competição que reúne Flamengo, Corinthians, Palmeiras, JEC e Cruzeiro.',

    'O campeonato reúne cinco equipes em uma competição no formato de pontos corridos, com turno e returno. Cada equipe disputará oito partidas, distribuídas ao longo de dez rodadas.',

    NULL,

    NULL,

    NOW(),

    TRUE,

    NULL

);


-- 22. CONFIRMAR SE OS DADOS FORAM INSERIDOS

-- Quantidade de equipes.

SELECT COUNT(*) AS total_times
FROM times;


-- Quantidade de partidas.

SELECT COUNT(*) AS total_partidas
FROM partidas;


-- Quantidade de partidas por rodada.

SELECT
    rodada,
    COUNT(*) AS total_partidas
FROM partidas
GROUP BY rodada
ORDER BY rodada;


-- Quantidade de jogos de cada equipe.

SELECT
    t.nome AS time,
    COUNT(p.id_partida) AS total_jogos
FROM times t

LEFT JOIN partidas p
    ON t.id_time = p.id_time_mandante
    OR t.id_time = p.id_time_visitante

GROUP BY t.id_time, t.nome
ORDER BY t.nome;


-- Conferência dos confrontos.

SELECT
    p.rodada,
    mandante.nome AS mandante,
    visitante.nome AS visitante,
    p.data_hora,
    e.nome AS estadio,
    p.status

FROM partidas p

INNER JOIN times mandante
    ON p.id_time_mandante = mandante.id_time

INNER JOIN times visitante
    ON p.id_time_visitante = visitante.id_time

INNER JOIN estadios e
    ON p.id_estadio = e.id_estadio

ORDER BY p.rodada, p.data_hora;


-- 23. CONFERENCIA DOS JOGADORES E TECNICOS

SELECT
    t.nome AS time,
    te.nome AS tecnico,
    COUNT(j.id_jogador) AS quantidade_jogadores

FROM times t

LEFT JOIN tecnicos te
    ON t.id_tecnico = te.id_tecnico

LEFT JOIN jogadores j
    ON t.id_time = j.id_time

GROUP BY
    t.id_time,
    t.nome,
    te.nome

ORDER BY t.id_time;

