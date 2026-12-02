--liquibase formatted sql

--changeset jennifer:1
CREATE TABLE usuarios (
    run VARCHAR(9) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    tipo VARCHAR(20) NOT NULL
);

--changeset jennifer:2
INSERT INTO usuarios (run, nombre, apellidos, correo, password_hash, tipo) VALUES
('111111111', 'Administrador', 'NutriVida', 'admin@gmail.com', '$2b$10$eGuosc65tvPIYwI6A/sWg.wVWVDPtbDs0FZrxXrbRCT3hC5wLO866', 'Administrador'),
('112223334', 'Pepito', 'fit', 'paciente@duoc.cl', '$2b$10$DxEpbsDVZ0Z0ZGTZ2Nbpq.gpmX2dFOW339Qn9rTvF2wb1hJNByO.K', 'Paciente');