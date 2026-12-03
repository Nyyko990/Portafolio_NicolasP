package Portafolio_NicolasP.controller;

import Portafolio_NicolasP.domain.Constante;
import Portafolio_NicolasP.service.ConstanteService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/constante")
public class ConstanteController {

    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    public ConstanteController(ConstanteService constanteService, MessageSource messageSource) {
        this.constanteService = constanteService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var lista = constanteService.getConstantes();
        model.addAttribute("constantes", lista);
        model.addAttribute("totalConstantes", lista.size());
        return "/constante/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Constante constante, RedirectAttributes redirectAttributes) {
        try {
            constanteService.save(constante);
            redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, Locale.getDefault()));
        } catch (DataIntegrityViolationException e) {
            //El atributo es único, no se permite repetirlo
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage("constante.error04", null, Locale.getDefault()));
        }
        return "redirect:/constante/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idConstante, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String detalle = "mensaje.eliminado";
        try {
            constanteService.delete(idConstante);
        } catch (IllegalArgumentException e) {
            titulo = "error"; //La constante no existe
            detalle = "constante.error01";
        } catch (IllegalStateException e) {
            titulo = "error"; //La constante tiene datos asociados
            detalle = "constante.error02";
        } catch (Exception e) {
            titulo = "error"; //Cualquier otro error inesperado
            detalle = "constante.error03";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(detalle, null, Locale.getDefault()));
        return "redirect:/constante/listado";
    }

    @GetMapping("/modificar/{idConstante}")
    public String modificar(@PathVariable("idConstante") Integer idConstante, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("constante", constanteService.getConstante(idConstante));
            return "/constante/modifica";
        } catch (NoSuchElementException e) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage("constante.error01", null, Locale.getDefault()));
            return "redirect:/constante/listado";
        }
    }
}
