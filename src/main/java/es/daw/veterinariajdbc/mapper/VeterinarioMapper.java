package es.daw.veterinariajdbc.mapper;

import es.daw.veterinariajdbc.dto.VeterinarioDto;
import es.daw.veterinariajdbc.model.Veterinario;
import org.springframework.stereotype.Component;

/** Convierte entre VeterinarioDto y Veterinario. Solo convierte: no usa servicios ni repositorios. */
@Component
public class VeterinarioMapper {

    public VeterinarioDto toDto(Veterinario veterinario) {
        VeterinarioDto dto = new VeterinarioDto();
        dto.setId(veterinario.getId());
        dto.setNombre(veterinario.getNombre());
        return dto;
    }

    public Veterinario toModelEntity(VeterinarioDto dto) {
        return new Veterinario(dto.getId(), dto.getNombre());
    }
}
