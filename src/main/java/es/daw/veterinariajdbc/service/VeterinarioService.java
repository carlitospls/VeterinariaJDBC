package es.daw.veterinariajdbc.service;

import es.daw.veterinariajdbc.exception.RecursoNoEncontradoException;
import es.daw.veterinariajdbc.exception.VeterinarioCompletoException;
import es.daw.veterinariajdbc.exception.VeterinarioConMascotaException;
import es.daw.veterinariajdbc.exception.VeterinarioDuplicadoException;
import es.daw.veterinariajdbc.model.Mascota;
import es.daw.veterinariajdbc.model.Veterinario;
import es.daw.veterinariajdbc.repository.VeterinarioRepository;
import es.daw.veterinariajdbc.repository.MascotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;
    private final MascotaRepository mascotaRepository;


    public List<Veterinario> listar() {
        return veterinarioRepository.findAll();
    }

    public Veterinario buscarPorId(Integer id) {
        return veterinarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el veterinario indicada"));
    }

    public Veterinario crear(Veterinario veterinario) {
        veterinario.setNombre(veterinario.getNombre().trim());
        prepararParaGuardarVterinario(veterinario);
        veterinarioRepository.save(veterinario);
        return veterinario;
    }

    public Veterinario actualizar(Veterinario veterinario) {
        buscarPorId(veterinario.getId());
        veterinario.setNombre(veterinario.getNombre().trim());
        prepararParaGuardarVterinario(veterinario);
        veterinarioRepository.update(veterinario);
        return veterinario;
    }
    private void prepararParaGuardarVterinario(Veterinario veterinario){

        veterinario.setNombre(veterinario.getNombre().trim());

        List<Veterinario> veterinariosConEseNombre = veterinarioRepository.findAll().stream()
                .filter(v-> v.getNombre().trim().equalsIgnoreCase(veterinario.getNombre())).toList();

        if(!veterinariosConEseNombre.isEmpty()){
            throw new VeterinarioDuplicadoException(veterinario.getNombre());
        }
    }

    /**
     * Borra el veterinario y devuelve cuántas mascotas tenía.
     * Las mascotas NO se borran aquí: lo hace la BD por el ON DELETE CASCADE.
     * Por eso hay que contarlos antes: después ya no existen.
     */
    public int borrar(Integer id) {

        int numMascotas = mascotaRepository.countByVeterinarioId(id);

        if (numMascotas > 0) {
            throw new VeterinarioConMascotaException(veterinarioRepository.findById(id).get().getNombre(), numMascotas);
        }
        veterinarioRepository.delete(id);
        return numMascotas;
    }
}