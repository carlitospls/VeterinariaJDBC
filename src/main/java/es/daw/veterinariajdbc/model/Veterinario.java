package es.daw.veterinariajdbc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Fila de la tabla VETERINARIO.
 * POJO sin anotaciones: ni de persistencia ni de validación.
 * Las validaciones del formulario están en VeterinarioDto.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Veterinario {

    private Integer id;
    private String nombre;
}