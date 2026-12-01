--liquibase formatted sql

--changeset jennifer:1
CREATE TABLE reservas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    correo_paciente VARCHAR(100) NOT NULL,
    fecha DATE NOT NULL,
    hora VARCHAR(20) NOT NULL,
    total INT NOT NULL
);

--changeset jennifer:2
CREATE TABLE reserva_detalle (
    reserva_id BIGINT NOT NULL,
    posicion INT NOT NULL,
    plan_id BIGINT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    precio INT NOT NULL,
    cantidad INT NOT NULL,
    PRIMARY KEY (reserva_id, posicion),
    FOREIGN KEY (reserva_id) REFERENCES reservas(id)
);