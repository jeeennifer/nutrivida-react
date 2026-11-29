--liquibase formatted sql

--changeset jennifer:1
CREATE TABLE planes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    etiqueta VARCHAR(50) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    descripcion_larga VARCHAR(500),
    precio INT NOT NULL,
    stock INT NOT NULL,
    imagen VARCHAR(255)
);

--changeset jennifer:2
CREATE TABLE plan_incluye (
    plan_id BIGINT NOT NULL,
    posicion INT NOT NULL,
    detalle VARCHAR(150) NOT NULL,
    PRIMARY KEY (plan_id, posicion),
    FOREIGN KEY (plan_id) REFERENCES planes(id)
);

--changeset jennifer:3
INSERT INTO planes (id, etiqueta, nombre, descripcion, descripcion_larga, precio, stock, imagen) VALUES
(1, 'Nutrición Deportiva', 'Consulta Deportiva con Ana Soto', 'Evaluación completa enfocada en rendimiento físico y masa muscular.', 'Primera evaluación completa enfocada en rendimiento físico y masa muscular, diseñada para alcanzar tus metas deportivas.', 25000, 10, '/assets/img/plan-consulta.jpg'),
(2, 'Pérdida de Peso', 'Seguimiento con Matías Reyes', 'Controles mensuales con mediciones y ajuste de tu plan calórico.', 'Seguimiento mensual con mediciones antropométricas y ajuste progresivo de tu plan calórico para una baja de peso sostenible.', 18000, 15, '/assets/img/plan-seguimiento.jpg'),
(3, 'Vegetariana / Vegana', 'Plan Integral con Valentina García', 'Programa de 3 meses para transición a alimentación basada en plantas.', 'Programa de 3 meses pensado para transicionar de forma segura y balanceada hacia una alimentación basada en plantas.', 75000, 8, '/assets/img/plan-integral.jpg'),
(4, 'Enf. Metabólicas', 'Asesoría Clínica con Luis Pérez', 'Tratamiento nutricional especializado para resistencia a la insulina, diabetes y colesterol.', 'Tratamiento nutricional especializado, en conjunto con tu médico tratante, para resistencia a la insulina, diabetes y colesterol.', 35000, 12, '/assets/img/plan-clinico.jpg');

--changeset jennifer:4
INSERT INTO plan_incluye (plan_id, posicion, detalle) VALUES
(1, 0, 'Evaluación antropométrica'),
(1, 1, 'Plan de alimentación deportivo'),
(1, 2, 'Informe con recomendaciones'),
(1, 3, '1 control de seguimiento'),
(2, 0, 'Control mensual'),
(2, 1, 'Ajuste de plan calórico'),
(2, 2, 'Medición de composición corporal'),
(2, 3, 'Soporte por WhatsApp'),
(3, 0, '3 controles mensuales'),
(3, 1, 'Plan de suplementación si corresponde'),
(3, 2, 'Recetario personalizado'),
(3, 3, 'Educación nutricional'),
(4, 0, 'Evaluación clínica inicial'),
(4, 1, 'Plan de alimentación terapéutico'),
(4, 2, 'Coordinación con médico tratante'),
(4, 3, '2 controles de seguimiento');