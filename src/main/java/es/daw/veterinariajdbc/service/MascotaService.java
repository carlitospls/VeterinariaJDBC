package es.daw.veterinariajdbc.service;

import es.daw.veterinariajdbc.exception.ChipDuplicadoException;
import es.daw.veterinariajdbc.exception.RecursoNoEncontradoException;
import es.daw.veterinariajdbc.model.Veterinario;
import es.daw.veterinariajdbc.model.Mascota;
import es.daw.veterinariajdbc.repository.VeterinarioRepository;
import es.daw.veterinariajdbc.repository.MascotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;



    /** Todos los filtros son opcionales: si llega null, ese filtro no se aplica. */
    public List<Mascota> buscar(Integer veterinarioId, Integer anioDesde, Integer anioHasta) {
        return mascotaRepository.findAll().stream()
                .filter(m -> veterinarioId == null || m.getVeterinario().getId().equals(veterinarioId))
                .filter(m -> anioDesde == null || m.getFechaNacimiento().getYear() >= anioDesde)
                .filter(m -> anioHasta == null || m.getFechaNacimiento().getYear() <= anioHasta)
                .toList();
    }

    public Mascota buscarPorChip(String chip) {
        return mascotaRepository.findByChip(chip)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la mascota con chip " + chip));
    }

    public Mascota crear(Mascota mascota) {
        // Regla de negocio: el chip no se puede repetir
        if (mascotaRepository.findByChip(mascota.getChip()).isPresent()) {
            throw new ChipDuplicadoException(mascota.getChip());
        }
        prepararParaGuardar(mascota);
        mascotaRepository.save(mascota);
        return mascota;
    }

    /**
     * La mascota llega del mapper sin id, porque el DTO no lo lleva.
     * Lo localizamos por chip para recuperar su id, que es lo que usa el repositorio.
     */
    public Mascota actualizar(Mascota mascota) {
        Mascota existente = buscarPorChip(mascota.getChip());
        mascota.setId(existente.getId());
        prepararParaGuardar(mascota);
        mascotaRepository.update(mascota);
        return mascota;
    }

    public void borrar(String chip) {
        Mascota mascota = buscarPorChip(chip);
        mascotaRepository.delete(mascota.getId());
    }

    // Reglas comunes a crear y actualizar
    private void prepararParaGuardar(Mascota mascota) {
        mascota.setNombre(mascota.getNombre().trim());

        // Regla de negocio: el veterinario tiene que existir
        Integer veterinarioId = mascota.getVeterinario().getId();
        Veterinario veterinario = veterinarioRepository.findById(veterinarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el veterinario indicada"));
        mascota.setVeterinario(veterinario);   // ahora lleva también el nombre
    }
}