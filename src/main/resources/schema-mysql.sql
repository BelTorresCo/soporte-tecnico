-- Esquema para MySQL / MariaDB (XAMPP). Idempotente: se ejecuta en cada arranque.
CREATE TABLE IF NOT EXISTS cliente (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(120) NOT NULL,
    documento   VARCHAR(11)  NOT NULL,
    correo      VARCHAR(120) NOT NULL,
    tipo        VARCHAR(15)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_cliente_documento UNIQUE (documento),
    CONSTRAINT ck_cliente_tipo CHECK (tipo IN ('REGULAR', 'CORPORATIVO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tecnico (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(120) NOT NULL,
    especialidad  VARCHAR(10)  NOT NULL,
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT ck_tecnico_especialidad CHECK (especialidad IN ('SOFTWARE', 'HARDWARE', 'AMBAS'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS solicitud (
    id                  BIGINT         NOT NULL AUTO_INCREMENT,
    codigo              VARCHAR(40)    NOT NULL,
    cliente_id          BIGINT         NOT NULL,
    tecnico_id          BIGINT         NULL,
    tipo_servicio       VARCHAR(10)    NOT NULL,
    cantidad_equipos    INT            NOT NULL,
    prioridad           VARCHAR(10)    NOT NULL,
    costo_total         DECIMAL(10, 2) NOT NULL,
    estado              VARCHAR(15)    NOT NULL,
    fecha_registro      DATETIME       NOT NULL,
    diagnostico         VARCHAR(500)   NULL,
    motivo_cancelacion  VARCHAR(500)   NULL,
    version             BIGINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_solicitud_codigo UNIQUE (codigo),
    CONSTRAINT fk_solicitud_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT fk_solicitud_tecnico FOREIGN KEY (tecnico_id) REFERENCES tecnico (id),
    CONSTRAINT ck_solicitud_equipos CHECK (cantidad_equipos BETWEEN 1 AND 10),
    INDEX ix_solicitud_fecha (fecha_registro),
    INDEX ix_solicitud_estado (estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS historial_estado (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    solicitud_id    BIGINT        NOT NULL,
    estado_anterior VARCHAR(15)   NULL,
    estado_nuevo    VARCHAR(15)   NOT NULL,
    detalle         VARCHAR(500)  NOT NULL,
    fecha_cambio    DATETIME      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_historial_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitud (id),
    INDEX ix_historial_solicitud (solicitud_id, fecha_cambio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Pregunta 04: claves Idempotency-Key ya procesadas por POST /api/solicitudes.
CREATE TABLE IF NOT EXISTS idempotencia (
    clave        VARCHAR(100) NOT NULL,
    huella       VARCHAR(64)  NOT NULL,
    solicitud_id BIGINT       NOT NULL,
    fecha        DATETIME     NOT NULL,
    PRIMARY KEY (clave)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
