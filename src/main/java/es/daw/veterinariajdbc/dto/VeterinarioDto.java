package es.daw.veterinariajdbc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Datos de el veterinario entre la vista y el controlador.
 * El id viaja porque el veterinario no tiene clave de negocio: lo necesitan las URL
 * de edición y borrado y el value del select. Nunca se muestra como dato.
 */
@Data
@NoArgsConstructor
public class VeterinarioDto {

    private Integer id;      // null = alta, con valor = edición

    @NotBlank(message = "{veterinario.nombre.obligatorio}")
    @Size(max = 100, message = "{veterinario.nombre.tamanio}")
    private String nombre;
}