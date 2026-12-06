-- Se borran en orden inverso a las dependencias (primero la tabla "hija")
DROP TABLE IF EXISTS mascota;
DROP TABLE IF EXISTS veterinario;

-- Tabla "padre": lado 1 de la relación
CREATE TABLE veterinario (
                             id     INT          AUTO_INCREMENT PRIMARY KEY,
                             nombre VARCHAR(100) NOT NULL
);

-- Tabla "hija": lado N de la relación (cada mascota la atiende UN veterinario)
CREATE TABLE mascota (
                         id               INT         AUTO_INCREMENT PRIMARY KEY,  -- clave técnica: no se publica
                         chip             VARCHAR(15) NOT NULL,                    -- clave de negocio: 15 dígitos
                         nombre           VARCHAR(50) NOT NULL,
                         veterinario_id   INT         NOT NULL,
                         fecha_nacimiento DATE        NOT NULL,
                         vacunas          INT         NOT NULL,
                         CONSTRAINT uq_mascota_chip UNIQUE (chip),
    -- ON DELETE CASCADE: al borrar un veterinario, la BD borra también sus mascotas.
    -- Sin esta cláusula, el DELETE de un veterinario con mascotas daría un error de integridad.
                         CONSTRAINT fk_mascota_veterinario
                             FOREIGN KEY (veterinario_id) REFERENCES veterinario (id) ON DELETE CASCADE
);
