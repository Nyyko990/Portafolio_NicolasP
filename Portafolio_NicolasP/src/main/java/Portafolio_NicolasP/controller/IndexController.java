package Portafolio_NicolasP.controller;

import Portafolio_NicolasP.domain.Categoria;
import Portafolio_NicolasP.domain.Producto;
import Portafolio_NicolasP.service.CategoriaService;
import Portafolio_NicolasP.service.ProductoService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class IndexController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    //inyección por constructor
    public IndexController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("productos", productoService.getProductos(true));
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "index";
    }

    @GetMapping("/consultas/{idCategoria}")
    public String consultaPorCategoria(@PathVariable("idCategoria") Integer idCategoria, Model model) {
        model.addAttribute("idCategoriaActual", idCategoria);
        Optional<Categoria> categoriaOpt = categoriaService.getCategoria(idCategoria);
        //si la categoría no existe, la lista de productos queda vacía
        List<Producto> productos = categoriaOpt.isPresent() ? categoriaOpt.get().getProductos() : List.of();
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        return "index";
    }
}
