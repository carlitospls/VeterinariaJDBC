package es.daw.veterinariajdbc.controller;

import es.daw.veterinariajdbc.dto.VeterinarioDto;
import es.daw.veterinariajdbc.dto.FiltroMascotasDto;
import es.daw.veterinariajdbc.dto.MascotaDto;
import es.daw.veterinariajdbc.exception.*;
import es.daw.veterinariajdbc.mapper.VeterinarioMapper;
import es.daw.veterinariajdbc.mapper.MascotaMapper;
import es.daw.veterinariajdbc.model.Mascota;
import es.daw.veterinariajdbc.service.VeterinarioService;
import es.daw.veterinariajdbc.service.MascotaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/mascotas")
@RequiredArgsConstructor
public class MascotaController {

    private final MascotaService mascotaService;
    private final VeterinarioService veterinarioService;
    private final MascotaMapper mascotaMapper;
    private final VeterinarioMapper veterinarioMapper;

    /** Disponible en todas las vistas de este controlador, también al volver con errores. */
    @ModelAttribute("veterinarios")
    public List<VeterinarioDto> veterinarios() {
        return veterinarioService.listar().stream()
                .map(veterinarioMapper::toDto)
                .toList();
    }

    // READ: listado con filtros opcionales
    @GetMapping
    public String listar(@Valid @ModelAttribute("filtro") FiltroMascotasDto filtro,
                         BindingResult result,
                         Model model) {

        Integer desde = filtro.getAnioDesde();
        Integer hasta = filtro.getAnioHasta();
        if (desde != null && hasta != null && hasta < desde) {
            result.rejectValue("anioHasta", "filtro.rango.invalido");
        }

        // Con errores no se añade "mascotas": la vista no muestra la tabla
        if (!result.hasErrors()) {
            List<MascotaDto> mascotas = mascotaService.buscar(filtro.getVeterinarioId(), desde, hasta, filtro.getNombreMascota(), filtro.getMostrar(), filtro.getOrden(), filtro.isSoloCachorros(), filtro.isPendientes())
                    .stream()
                    .map(mascotaMapper::toDto)
                    .toList();
            model.addAttribute("mascotas", mascotas);
        }

        return "mascotas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("mascotaDto", new MascotaDto());
        return "mascotas/formulario";
    }

    @GetMapping("/editar/{chip}")
    public String editar(@PathVariable String chip, Model model) {
        Mascota mascota = mascotaService.buscarPorChip(chip);   // 404 si no existe
        model.addAttribute("mascotaDto", mascotaMapper.toDto(mascota));
        return "mascotas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute MascotaDto mascotaDto,
                          BindingResult result,
                          RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "mascotas/formulario";
        }

        Mascota mascota = mascotaMapper.toModelEntity(mascotaDto);

        try {                                          // ← el try se abre AQUÍ, antes del if
            if (mascotaDto.isEdicion()) {
                Mascota actualizada = mascotaService.actualizar(mascota);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Mascota " + actualizada.getNombre() + " actualizada");
            } else {
                Mascota creada = mascotaService.crear(mascota);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Mascota " + creada.getNombre() + " creada");
            }
        } catch (ChipDuplicadoException e) {           // ← y los catch van DESPUÉS de cerrar el if/else
            result.rejectValue("chip", "mascota.chip.duplicado");
            return "mascotas/formulario";
        } catch (VeterinarioCompletoException e) {
            result.rejectValue("veterinarioId", "mascota.veterinario.completo");
            return "mascotas/formulario";
        }

        return "redirect:/mascotas";
    }

    @PostMapping("/borrar/{chip}")
    public String borrar(@PathVariable String chip,
                         RedirectAttributes redirectAttributes) {
        try {
            Mascota mascota = mascotaService.buscarPorChip(chip);
            mascotaService.borrar(chip);

            redirectAttributes.addFlashAttribute("mensaje", "Mascota " + mascota.getNombre() + " borrada");
        }catch (MascotaCachorroException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());

        }
        return "redirect:/mascotas";
    }
    @PostMapping("/vacunar/{chip}")
    public String vacunar(@PathVariable String chip,
                         RedirectAttributes redirectAttributes) {
        try {
            mascotaService.vacunar(chip);
            redirectAttributes.addFlashAttribute("mensaje", "Vacuna registrada para " + mascotaService.buscarPorChip(chip).getNombre() + ". LLeva " + mascotaService.buscarPorChip(chip).getVacunas() + " de 5");

        } catch (VacunacionCompletaException | MascotaDemasiadoJovenException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());

        }
        return "redirect:/mascotas";
    }
    @PostMapping("/anular/{chip}")
    public String anular(@PathVariable String chip,
                          RedirectAttributes redirectAttributes) {
        try {
            mascotaService.anular(chip);
            redirectAttributes.addFlashAttribute("mensaje", "Vacuna anulada para " + mascotaService.buscarPorChip(chip).getNombre() + ". LLeva " + mascotaService.buscarPorChip(chip).getVacunas() + " de 5");

        } catch (SinVacunasException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());

        }
        return "redirect:/mascotas";
    }
}