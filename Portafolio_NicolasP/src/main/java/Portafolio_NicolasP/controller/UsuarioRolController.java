package Portafolio_NicolasP.controller;

import Portafolio_NicolasP.domain.Usuario;
import Portafolio_NicolasP.service.UsuarioService;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuario_rol")
public class UsuarioRolController {

    private final UsuarioService usuarioService;

    public UsuarioRolController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    //Vista inicial, todavía sin usuario
    @GetMapping("/mantenimiento")
    public String mantenimiento(Model model) {
        model.addAttribute("usuario", new Usuario());
        //Se inicializan listas vacías para evitar errores en Thymeleaf
        model.addAttribute("rolesAsignados", Collections.emptySet());
        model.addAttribute("rolesDisponibles", Collections.emptyList());
        return "/usuario_rol/mantenimiento";
    }

    //Busca el usuario y muestra sus roles asignados y los disponibles
    @GetMapping("/buscar")
    public String buscarUsuario(@RequestParam("username") String username, Model model) {
        Usuario usuario = usuarioService.getUsuarioPorUsernameConRoles(username).orElse(null);

        if (usuario == null) {
            //Se usa un usuario vacío para que el formulario de búsqueda siga funcionando
            model.addAttribute("usuario", new Usuario());
            model.addAttribute("usuarioNoEncontrado", true);
            model.addAttribute("usernameBuscado", username);
            model.addAttribute("rolesAsignados", Collections.emptySet());
            model.addAttribute("rolesDisponibles", Collections.emptyList());
            return "/usuario_rol/mantenimiento";
        }

        //Los roles disponibles son los que el usuario todavía no tiene
        List<String> rolesDisponibles = usuarioService.getRolesNombres().stream()
                .filter(rolNombre -> usuario.getRoles().stream()
                .noneMatch(rolAsignado -> rolAsignado.getRol().equals(rolNombre)))
                .toList();

        model.addAttribute("usuario", usuario);
        model.addAttribute("rolesAsignados", usuario.getRoles());
        model.addAttribute("rolesDisponibles", rolesDisponibles);
        return "/usuario_rol/mantenimiento";
    }

    //Asigna un rol al usuario
    @PostMapping("/agregar")
    public String agregarRol(@RequestParam("username") String username,
            @RequestParam("nombreRol") String nombreRol,
            RedirectAttributes redirectAttributes) {
        usuarioService.asignarRolPorUsername(username, nombreRol);
        //Se recarga la búsqueda para ver el usuario actualizado
        redirectAttributes.addAttribute("username", username);
        return "redirect:/usuario_rol/buscar";
    }

    //Revoca un rol al usuario
    @PostMapping("/eliminar")
    public String eliminarRol(@RequestParam("username") String username,
            @RequestParam("idRol") Integer idRol,
            RedirectAttributes redirectAttributes) {
        usuarioService.eliminarRol(username, idRol);
        redirectAttributes.addAttribute("username", username);
        return "redirect:/usuario_rol/buscar";
    }
}
