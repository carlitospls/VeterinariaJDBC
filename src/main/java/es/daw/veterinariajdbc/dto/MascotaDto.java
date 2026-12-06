package es.daw.veterinariajdbc.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Datos de la mascota entre la vista y el controlador.
 *
 * - No lleva id: el id de la mascota no se publica nunca.
 * - edicion: false = alta, true = edición. Viaja oculto en el formulario.
 * - veterinarioId: lo que envía el select.
 * - veterinarioNombre: solo para mostrar en el listado.
 */
@Data
@NoArgsConstructor
public class MascotaDto {

    // Con @NotNull + @Pattern, un campo vacío da un único error.
    // Con @NotBlank + @Pattern saldrían dos errores a la vez.
    @NotNull(message = "{mascota.chip.formato}")
    @Pattern(regexp = "\\d{15}", message = "{mascota.chip.formato}")
    private String chip;

    private boolean edicion;

    @NotBlank(message = "{mascota.nombre.obligatorio}")
    @Size(max = 50, message = "{mascota.nombre.tamanio}")
    private String nombre;

    @NotNull(message = "{mascota.veterinario.obligatorio}")
    private Integer veterinarioId;

    private String veterinarioNombre;

    // El navegador envía la fecha como 2026-11-03.
    // @DateTimeFormat le indica a Spring ese formato, tanto al recibir el dato
    // como al escribirlo en el <input type="date"> al editar.
    @NotNull(message = "{mascota.fecha.obligatoria}")
    @PastOrPresent(message = "{mascota.fecha.futura}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;

    @NotNull(message = "Es obligatorio introducir el número de vacunas")
    @Min(value= 0, message = "Debe estar entre 0 y 5")
    @Max(value = 5, message = "Debe estar entre 0 y 5")
    private Integer vacunas;
}
