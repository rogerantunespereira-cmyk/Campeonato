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
    divisao VARCHAR(255),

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
('Clarence Seedorf', 'Holandês'),
('Leonardo Jardim', 'Português'),
('Dorival Junior', 'Brasileiro'),
('Artur Jorge', 'Português'),
('Diego Souza', 'Brasileiro');
INSERT INTO equipes
(nome_time, sigla, cidade, id_campeonato, id_tecnico, pais, divisao)
VALUES
('Corinthians', 'COR', 'São Paulo', 1, 1, 'Brasil', 'Série A'),
('Flamengo', 'FLA', 'Rio de Janeiro', 1, 2, 'Brasil', 'Série A'),
('São Paulo', 'SPFC', 'São Paulo', 1, 3, 'Brasil', 'Série A'),
('Cruzeiro', 'CRU', 'Belo Horizonte', 1, 4, 'Brasil', 'Série A'),
('Joinville', 'JEC', 'Joinville', 1, 5, 'Brasil', 'Série D');
