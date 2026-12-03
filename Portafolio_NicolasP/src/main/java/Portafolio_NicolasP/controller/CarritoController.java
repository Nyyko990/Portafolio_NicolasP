package Portafolio_NicolasP.controller;

import Portafolio_NicolasP.domain.Factura;
import Portafolio_NicolasP.domain.Item;
import Portafolio_NicolasP.domain.Usuario;
import Portafolio_NicolasP.service.CarritoService;
import Portafolio_NicolasP.service.FacturaService;
import Portafolio_NicolasP.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final FacturaService facturaService;
    private final MessageSource messageSource;

    public CarritoController(CarritoService carritoService, UsuarioService usuarioService,
            FacturaService facturaService, MessageSource messageSource) {
        this.carritoService = carritoService;
        this.usuarioService = usuarioService;
        this.facturaService = facturaService;
        this.messageSource = messageSource;
    }

    //Muestra el contenido del carrito
    @GetMapping("/carrito/listado")
    public String listado(HttpSession session, Model model) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(carrito));
        return "/carrito/listado";
    }

    //Agrega un producto al carrito (se invoca por AJAX desde addCart y devuelve un fragmento)
    @PostMapping("/carrito/agregar")
    public ModelAndView agregar(@RequestParam("idProducto") Integer idProducto,
            HttpSession session, Model model) {
        try {
            List<Item> carrito = carritoService.obtenerCarrito(session);
            //El servicio asume cantidad = 1
            carritoService.agregarProducto(carrito, idProducto);
            carritoService.guardarCarrito(session, carrito);

            model.addAttribute("carritoTotal", carritoService.calcularTotal(carrito));
            model.addAttribute("listaItems", carrito);
            return new ModelAndView("/carrito/fragmentos :: verCarrito", model.asMap());
        } catch (RuntimeException e) {
            //Stock insuficiente o producto inexistente
            model.addAttribute("errorMensaje", e.getMessage());
            return new ModelAndView("/errores/fragmentos :: errorMensaje", model.asMap());
        }
    }

    //Elimina un item del carrito
    @PostMapping("/carrito/eliminar/{idProducto}")
    public String eliminarItem(@PathVariable("idProducto") Integer idProducto,
            HttpSession session, RedirectAttributes redirectAttributes) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        carritoService.eliminarItem(carrito, idProducto);
        carritoService.guardarCarrito(session, carrito);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("carrito.eliminado", null, Locale.getDefault()));
        return "redirect:/carrito/listado";
    }

    //Muestra el formulario para cambiar la cantidad de un item
    @GetMapping("/carrito/modificar/{idProducto}")
    public String modificar(@PathVariable("idProducto") Integer idProducto,
            HttpSession session, Model model) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        Item item = carritoService.buscarItem(carrito, idProducto);
        if (item == null) {
            //El item no está en el carrito
            return "redirect:/carrito/listado";
        }
        model.addAttribute("item", item);
        return "/carrito/modifica";
    }

    //Actualiza la cantidad de un item desde el formulario
    @PostMapping("/carrito/actualizar")
    public String actualizarCantidad(@RequestParam("producto.idProducto") Integer idProducto,
            @RequestParam("cantidad") int nuevaCantidad,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            List<Item> carrito = carritoService.obtenerCarrito(session);
            carritoService.actualizarCantidad(carrito, idProducto, nuevaCantidad);
            carritoService.guardarCarrito(session, carrito);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/listado";
    }

    //Procesa la compra (checkout) con el usuario autenticado
    @GetMapping("/facturar/carrito")
    public String facturarCarrito(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            List<Item> carrito = carritoService.obtenerCarrito(session);

            //Usuario autenticado
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Usuario usuario = usuarioService.getUsuarioPorUsername(auth.getName())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

            //La lógica transaccional ocurre en el servicio
            Factura factura = carritoService.procesarCompra(carrito, usuario);

            //Se limpia el carrito solo después de una compra exitosa
            carritoService.limpiarCarrito(session);

            //El id de la factura viaja como flash attribute hacia la página de confirmación
            redirectAttributes.addFlashAttribute("idFactura", factura.getIdFactura());
            redirectAttributes.addFlashAttribute("mensaje",
                    messageSource.getMessage("carrito.compra.ok", new Object[]{String.valueOf(factura.getIdFactura())}, Locale.getDefault()));
            return "redirect:/carrito/verFactura";
        } catch (RuntimeException e) {
            //Errores de stock, carrito vacío o de la transacción
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("carrito.error.compra", new Object[]{e.getMessage()}, Locale.getDefault()));
            return "redirect:/carrito/listado";
        }
    }

    //Muestra la factura recién generada
    @GetMapping("/carrito/verFactura")
    public String verFactura(Model model) {
        //El id llega como flash attribute, si se entra directo a la URL no existe
        Integer idFactura = (Integer) model.getAttribute("idFactura");
        if (idFactura == null) {
            return "redirect:/";
        }
        Factura factura = facturaService.getFacturaConVentas(idFactura);
        model.addAttribute("factura", factura);
        return "/carrito/verFactura";
    }
}
