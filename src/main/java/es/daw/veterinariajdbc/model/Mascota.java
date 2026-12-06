package es.daw.veterinariajdbc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Fila de la tabla MASCOTA.
 *
 * - id: clave técnica. Se usa internamente y no se publica.
 * - chip: clave de negocio. Es lo que ve el usuario y lo que viaja en las URL.
 * - veterinario: objeto completo, no el INT de la columna veterinario_id.
 * - fechaNacimiento: LocalDate, una fecha sin hora ni zona horaria,
 *   que es el equivalente en Java al tipo DATE de la base de datos.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Mascota {

    private Integer id;
    private String chip;
    private String nombre;
    private Veterinario veterinario;
    private LocalDate fechaNacimiento;
    private Integer vacunas;
}
