DROP DATABASE IF EXISTS campeonato;
CREATE DATABASE campeonato;
USE campeonato;

CREATE TABLE IF NOT EXISTS campeonato (
    id_campeonato INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    ano INT NOT NULL,
    formato VARCHAR(255) NOT NULL,
    status_campeonato VARCHAR(255) NOT NULL,
    data_inicio DATE,
    data_fim DATE,

    PRIMARY KEY (id_campeonato)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS tecnicos (
    id_tecnico INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    nacionalidade VARCHAR(255),

    PRIMARY KEY (id_tecnico)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS estadios (
    id_estadio INT NOT NULL AUTO_INCREMENT,
    nome_estadio VARCHAR(255) NOT NULL,
    cidade VARCHAR(255) NOT NULL,
    capacidade INT,

    PRIMARY KEY (id_estadio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS patrocinadores (
    id_patrocinador INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    segmento VARCHAR(255),

    PRIMARY KEY (id_patrocinador)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS emissoras (
    id_emissora INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    tipo_transmissao VARCHAR(255) NOT NULL,

    PRIMARY KEY (id_emissora)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS equipes (
    id_time INT NOT NULL AUTO_INCREMENT,
    nome_time VARCHAR(255) NOT NULL,
    id_tecnico INT UNIQUE,
    sigla VARCHAR(255),
    id_campeonato INT NOT NULL,
    pais VARCHAR(255),
    cidade VARCHAR(255),
    divisao VARCHAR(255)

    PRIMARY KEY (id_time),

    CONSTRAINT fk_equipes_campeonato
        FOREIGN KEY (id_campeonato)
        REFERENCES campeonato(id_campeonato),

    CONSTRAINT fk_equipes_tecnico
        FOREIGN KEY (id_tecnico)
        REFERENCES tecnicos(id_tecnico)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS jogadores (
    id_jogador INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    data_nascimento DATE,
    posicao VARCHAR(255),
    numero_camisa INT,
    id_time INT NOT NULL,

    PRIMARY KEY (id_jogador),

    CONSTRAINT uk_jogador_time_numero
        UNIQUE (id_time, numero_camisa),

    CONSTRAINT fk_jogador_time
        FOREIGN KEY (id_time)
        REFERENCES equipes(id_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS partidas (
    id_partida INT NOT NULL AUTO_INCREMENT,
    rodada INT NOT NULL,
    data_hora DATETIME NOT NULL,
    gols_mandante INT,
    gols_visitante INT,
    status_partidas VARCHAR(255) NOT NULL,

    id_campeonato INT NOT NULL,
    id_time_mandante INT NOT NULL,
    id_time_visitante INT NOT NULL,
    id_estadio INT NOT NULL,

    PRIMARY KEY (id_partida),

    CONSTRAINT fk_partida_campeonato
        FOREIGN KEY (id_campeonato)
        REFERENCES campeonato(id_campeonato),

    CONSTRAINT fk_partida_mandante
        FOREIGN KEY (id_time_mandante)
        REFERENCES equipes(id_time),

    CONSTRAINT fk_partida_visitante
        FOREIGN KEY (id_time_visitante)
        REFERENCES equipes(id_time),

    CONSTRAINT fk_partida_estadio
        FOREIGN KEY (id_estadio)
        REFERENCES estadios(id_estadio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE IF NOT EXISTS patrocinios (
    id_patrocinio INT NOT NULL AUTO_INCREMENT,
    valor_contrato DECIMAL(12,2) NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,

    id_time INT NOT NULL,
    id_patrocinador INT NOT NULL,

    PRIMARY KEY (id_patrocinio),

    CONSTRAINT fk_patrocinio_time
        FOREIGN KEY (id_time)
        REFERENCES equipes(id_time),

    CONSTRAINT fk_patrocinio_patrocinador
        FOREIGN KEY (id_patrocinador)
        REFERENCES patrocinadores(id_patrocinador)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE IF NOT EXISTS transmissoes (
    id_transmissao INT NOT NULL AUTO_INCREMENT,
    link_transmissao VARCHAR(500),

    id_partida INT NOT NULL,
    id_emissora INT NOT NULL,

    PRIMARY KEY (id_transmissao),

    CONSTRAINT uk_transmissao_partida_emissora
        UNIQUE (id_partida, id_emissora),

    CONSTRAINT fk_transmissao_partida
        FOREIGN KEY (id_partida)
        REFERENCES partidas(id_partida),

    CONSTRAINT fk_transmissao_emissora
        FOREIGN KEY (id_emissora)
        REFERENCES emissoras(id_emissora)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE IF NOT EXISTS gols (
    id_gol INT NOT NULL AUTO_INCREMENT,
    minuto INT NOT NULL,
    acrescimos INT,
    gol_contra BOOLEAN NOT NULL DEFAULT FALSE,

    id_jogador INT NOT NULL,
    id_partida INT NOT NULL,

    PRIMARY KEY (id_gol),

    CONSTRAINT fk_gol_jogador
        FOREIGN KEY (id_jogador)
        REFERENCES jogadores(id_jogador),

    CONSTRAINT fk_gol_partida
        FOREIGN KEY (id_partida)
        REFERENCES partidas(id_partida)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL DEFAULT 'USUARIO',
    data_cadastro DATETIME NOT NULL,

    id_time_coracao INT,

    PRIMARY KEY (id_usuario),

    CONSTRAINT uk_usuario_email
        UNIQUE (email),

    CONSTRAINT fk_usuario_time_coracao
        FOREIGN KEY (id_time_coracao)
        REFERENCES equipes(id_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO campeonato
(nome, ano, formato, status_campeonato, data_inicio, data_fim)
VALUES
('Campeonato Brasileiro', 2026, 'Pontos corridos', 'EM_ANDAMENTO', '2026-01-15', '2026-12-15');

INSERT INTO tecnicos (nome, nacionalidade) VALUES
('Carlos Oliveira', 'Espanhola'),
('Roger Antunes', 'Espanhola'),
('Markus Schneider', 'Alemã'),
('Hans Müller', 'Alemã'),
('James Wilson', 'Inglesa'),
('Thomas Brown', 'Inglesa'),
('Marco Rossi', 'Italiana'),
('Giovanni Bianchi', 'Italiana'),
('Pierre Dubois', 'Francesa'),
('João Xavier', 'Portuguesa'),
('Ricardo Almeida', 'Brasileira'),
('Diego Fernández', 'Argentina'),
('Oliver Smith', 'Inglesa'),
('Klaus Weber', 'Alemã'),
('Lorenzo Romano', 'Italiana'),
('Javier García', 'Espanhola'),
('William Taylor', 'Inglesa'),
('Stefan Fischer', 'Alemã'),
('Gabriel Souza', 'Brasileira'),
('André Costa', 'Brasileira');

INSERT INTO equipes
(nome_time, sigla, cidade, id_campeonato, id_tecnico, pais, divisao)
VALUES
('Real Madrid', 'RMA', 'Madrid', 1, 1, 'Espanha', 1),
('Barcelona', 'BAR', 'Barcelona', 1, 2, 'Espanha', 1),
('Bayern de Munique', 'BAY', 'Munique', 1, 3, 'Alemanha', 1),
('Borussia Dortmund', 'BVB', 'Dortmund', 1, 4, 'Alemanha', 1),
('Manchester City', 'MCI', 'Manchester', 1, 5, 'Inglaterra', 1),
('Liverpool', 'LIV', 'Liverpool', 1, 6, 'Inglaterra', 1),
('Juventus', 'JUV', 'Turim', 1, 7, 'Itália', 1),
('Milan', 'MIL', 'Milão', 1, 8, 'Itália', 1),
('PSG', 'PSG', 'Paris', 1, 9, 'França', 1),
('Benfica', 'BEN', 'Lisboa', 1, 10, 'Portugal', 1),
('Santos Laguna', 'SLA', 'Torreón', 1, 11, 'México', 1),
('Boca Juniors', 'BOC', 'Buenos Aires', 1, 12, 'Argentina', 1),
('Sunderland', 'SUN', 'Sunderland', 1, 13, 'Inglaterra', 2),
('Schalke 04', 'S04', 'Gelsenkirchen', 1, 14, 'Alemanha', 2),
('Sampdoria', 'SAM', 'Gênova', 1, 15, 'Itália', 2),
('Deportivo La Coruña', 'DEP', 'La Coruña', 1, 16, 'Espanha', 2),
('Leicester City', 'LEI', 'Leicester', 1, 17, 'Inglaterra', 2),
('Hamburgo', 'HSV', 'Hamburgo', 1, 18, 'Alemanha', 1),
('Santos', 'SAN', 'Santos', 1, 19, 'Brasil', 1),
('Coritiba', 'CFC', 'Curitiba', 1, 20, 'Brasil', 2);

UPDATE times
SET
    nome_time = 'Corinthians',
    sigla = 'COR',
    cidade = 'São Paulo',
    pais = 'Brasil',
    divisao = 1
WHERE id_time = 11;