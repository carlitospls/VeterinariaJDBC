package es.daw.veterinariajdbc.mapper;

import es.daw.veterinariajdbc.dto.MascotaDto;
import es.daw.veterinariajdbc.model.Veterinario;
import es.daw.veterinariajdbc.model.Mascota;
import org.springframework.stereotype.Component;

/** Convierte entre MascotaDto y Mascota. Solo convierte: no usa servicios ni repositorios. */
@Component
public class MascotaMapper {

    /** Una mascota que viene de la BD ya existe: si se abre su formulario, es una edición. */
    public MascotaDto toDto(Mascota mascota) {
        MascotaDto dto = new MascotaDto();
        dto.setChip(mascota.getChip());
        dto.setEdicion(true);
        dto.setNombre(mascota.getNombre());
        dto.setVeterinarioId(mascota.getVeterinario().getId());
        dto.setVeterinarioNombre(mascota.getVeterinario().getNombre());
        dto.setFechaNacimiento(mascota.getFechaNacimiento());
        dto.setVacunas(mascota.getVacunas());
        return dto;
    }

    /**
     * La Mascota resultante no está completo:
     * - id es null, porque el DTO no lo lleva.
     * - El veterinario solo lleva su id.
     * MascotaService se encarga de completarlo.
     */
    public Mascota toModelEntity(MascotaDto dto) {
        Veterinario veterinario = new Veterinario(dto.getVeterinarioId(), null);
        return new Mascota(null, dto.getChip(), dto.getNombre(), veterinario, dto.getFechaNacimiento(), dto.getVacunas());
    }
}
