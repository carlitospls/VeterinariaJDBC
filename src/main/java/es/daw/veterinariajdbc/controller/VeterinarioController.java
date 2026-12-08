package es.daw.veterinariajdbc.controller;

import es.daw.veterinariajdbc.dto.VeterinarioDto;
import es.daw.veterinariajdbc.exception.VeterinarioConMascotaException;
import es.daw.veterinariajdbc.exception.VeterinarioDuplicadoException;
import es.daw.veterinariajdbc.mapper.VeterinarioMapper;
import es.daw.veterinariajdbc.model.Veterinario;
import es.daw.veterinariajdbc.service.VeterinarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/veterinarios")
@RequiredArgsConstructor
public class VeterinarioController {

    private final VeterinarioService veterinarioService;
    private final VeterinarioMapper veterinarioMapper;

    @GetMapping
    public String listar(Model model) {
        List<VeterinarioDto> veterinarios = veterinarioService.listar().stream()
                .map(veterinarioMapper::toDto)
                .toList();
        model.addAttribute("veterinarios", veterinarios);
        return "veterinarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("veterinarioDto", new VeterinarioDto());
        return "veterinarios/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Veterinario veterinario = veterinarioService.buscarPorId(id);   // 404 si no existe
        model.addAttribute("veterinarioDto", veterinarioMapper.toDto(veterinario));
        return "veterinarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute VeterinarioDto veterinarioDto,
                          BindingResult result,
                          RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "veterinarios/formulario";
        }

        Veterinario veterinario = veterinarioMapper.toModelEntity(veterinarioDto);

        try {
            if (veterinarioDto.getId() == null) {
                Veterinario creado = veterinarioService.crear(veterinario);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Veterinario " + creado.getNombre() + " creado");
            } else {
                Veterinario actualizado = veterinarioService.actualizar(veterinario);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Veterinario " + actualizado.getNombre() + " actualizado");
            }

        } catch (VeterinarioDuplicadoException e) {
            result.rejectValue("nombre", "veterinario.nombre.duplicado");
            return "veterinarios/formulario";
        }

        return "redirect:/veterinarios";
    }


    @PostMapping("/borrar/{id}")
    public String borrar(@PathVariable Integer id,
                         RedirectAttributes redirectAttributes) {
        String nombre = veterinarioService.buscarPorId(id).getNombre();
        try {
            int numMascotas = veterinarioService.borrar(id);
            String mascotas = numMascotas == 1 ? "1 mascota" : numMascotas + " mascotas";
            redirectAttributes.addFlashAttribute("mensaje",
                    "Veterinario " + nombre + " borrado junto con " + mascotas);

        } catch (VeterinarioConMascotaException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }


        return "redirect:/veterinarios";
    }
}



