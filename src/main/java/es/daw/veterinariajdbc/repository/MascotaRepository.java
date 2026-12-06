package es.daw.veterinariajdbc.repository;

import es.daw.veterinariajdbc.model.Mascota;

import java.util.List;
import java.util.Optional;

public interface MascotaRepository extends GenericRepository<Mascota, Integer> {

    /** El chip es la clave de negocio: el usuario identifica las mascotas por él. */
    Optional<Mascota> findByChip(String chip);

    /** Cuántas mascotas tiene un veterinario. Lo usa VeterinarioService antes de borrar. */
    int countByVeterinarioId(Integer veterinarioId);

}