package es.daw.veterinariajdbc.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Filtros del listado de mascotas. Todos son opcionales. */
@Data
@NoArgsConstructor
public class FiltroMascotasDto {

    private Integer veterinarioId;

    @Min(value = 2000, message = "{filtro.anio.rango}")
    @Max(value = 2100, message = "{filtro.anio.rango}")
    private Integer anioDesde;

    @Min(value = 2000, message = "{filtro.anio.rango}")
    @Max(value = 2100, message = "{filtro.anio.rango}")
    private Integer anioHasta;

    private String nombreMascota;

    @Min(value = 1, message = "Debe estar entre 1 y 10")
    @Max(value = 10, message = "Debe estar entre 1 y 10")
    private Integer mostrar;

    private String orden;

    private boolean soloCachorros;

    private boolean pendientes;

}
