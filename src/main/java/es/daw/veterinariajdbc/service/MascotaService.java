package es.daw.veterinariajdbc.service;

import es.daw.veterinariajdbc.exception.*;
import es.daw.veterinariajdbc.model.Veterinario;
import es.daw.veterinariajdbc.model.Mascota;
import es.daw.veterinariajdbc.repository.VeterinarioRepository;
import es.daw.veterinariajdbc.repository.MascotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;



    /** Todos los filtros son opcionales: si llega null, ese filtro no se aplica. */
    public List<Mascota> buscar(Integer veterinarioId, Integer anioDesde, Integer anioHasta, String nombreMascota, Integer mostrar, String orden, boolean soloCachorros, boolean pendientes) {

        LocalDate fechaCachorro = LocalDate.now().minusYears(1);

        if(mostrar == null){
            mostrar = mascotaRepository.findAll().size();
        }
        Comparator<Mascota> comparador;
        if("edad".equalsIgnoreCase(orden)){
            comparador = Comparator.comparing(Mascota::getFechaNacimiento).reversed();
        } else if  ("veterinario".equalsIgnoreCase(orden)) {
            comparador = Comparator.comparing((Mascota m) -> m.getVeterinario().getNombre()).thenComparing(Mascota::getNombre);
        } else if  ("vacunas".equalsIgnoreCase(orden)) {
            comparador = Comparator.comparing(Mascota::getVacunas).thenComparing(Mascota::getNombre);
        }
        else {
            comparador = Comparator.comparing(Mascota::getNombre);
        }
        return mascotaRepository.findAll().stream()
                .filter(m -> veterinarioId == null || m.getVeterinario().getId().equals(veterinarioId))
                .filter(m -> anioDesde == null || m.getFechaNacimiento().getYear() >= anioDesde)
                .filter(m -> anioHasta == null || m.getFechaNacimiento().getYear() <= anioHasta)
                .filter(m -> nombreMascota == null || nombreMascota.isBlank() || m.getNombre().toLowerCase().startsWith(nombreMascota.toLowerCase()))
                .filter(m -> !soloCachorros || m.getFechaNacimiento().isAfter(fechaCachorro))
                .filter(m -> !pendientes || m.getVacunas() < 5 )
                .sorted(comparador).limit(mostrar).toList();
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
       // LocalDate hoy = LocalDate.now();

        if(mascota.getFechaNacimiento().isAfter(LocalDate.now().minusYears(1))){
            throw new MascotaCachorroException(mascota.getNombre());
        }
//        List<Mascota>mascotasEnSeguimiento = mascotaRepository.findAll().stream()
//                    .filter(m -> m.getFechaNacimiento().minusYears(1).isAfter(hoy))
//                .toList();
//        if (mascotasEnSeguimiento.contains(mascota.getChip())) {
//            throw new MascotaCachorroException(chip);
//        }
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
        long cuantas = mascotaRepository.findAll().stream()
                .filter(m -> m.getVeterinario().getId().equals(veterinarioId)/* ¿esta mascota es del veterinario elegido? */)
                .filter(m -> !m.getChip().equals(mascota.getChip()))
                .count();
        
        if (cuantas >= 5){
            throw new VeterinarioCompletoException(veterinario.getNombre());
        }

    }

    public void vacunar(String chip) {

        Mascota mascota = buscarPorChip(chip);

        Integer vacunas = mascota.getVacunas();

        LocalDate edadVacunable = LocalDate.now().minusDays(60);

        if (vacunas == 5){
            throw new VacunacionCompletaException(mascota.getNombre());
        }
        if (!mascota.getFechaNacimiento().isBefore(edadVacunable)) {
            throw new MascotaDemasiadoJovenException(mascota.getNombre());
        }

        vacunas +=1;

        mascota.setVacunas(vacunas);

        mascotaRepository.update(mascota);

    }

    public void anular(String chip) {

        Mascota mascota = buscarPorChip(chip);

        Integer vacunas = mascota.getVacunas();

        if (vacunas == 0){
            throw new SinVacunasException(mascota.getNombre());
        }

        vacunas -=1;

        mascota.setVacunas(vacunas);

        mascotaRepository.update(mascota);

    }
}