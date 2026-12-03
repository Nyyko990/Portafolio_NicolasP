package Portafolio_NicolasP.service;

import Portafolio_NicolasP.domain.EstadoFactura;
import Portafolio_NicolasP.domain.Factura;
import Portafolio_NicolasP.domain.Item;
import Portafolio_NicolasP.domain.Producto;
import Portafolio_NicolasP.domain.Usuario;
import Portafolio_NicolasP.domain.Venta;
import Portafolio_NicolasP.repository.FacturaRepository;
import Portafolio_NicolasP.repository.ProductoRepository;
import Portafolio_NicolasP.repository.VentaRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarritoService {

    //Nombre del atributo de sesión donde se guarda el carrito
    private static final String ATTRIBUTE_CARRITO = "carrito";

    private final ProductoRepository productoRepository;
    private final FacturaRepository facturaRepository;
    private final VentaRepository ventaRepository;

    public CarritoService(ProductoRepository productoRepository,
            FacturaRepository facturaRepository,
            VentaRepository ventaRepository) {
        this.productoRepository = productoRepository;
        this.facturaRepository = facturaRepository;
        this.ventaRepository = ventaRepository;
    }

    //Gestión de la sesión
    public List<Item> obtenerCarrito(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<Item> carrito = (List<Item>) session.getAttribute(ATTRIBUTE_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
        }
        return carrito;
    }

    public void guardarCarrito(HttpSession session, List<Item> carrito) {
        session.setAttribute(ATTRIBUTE_CARRITO, carrito);
    }

    //Agrega una unidad del producto al carrito validando las existencias
    public void agregarProducto(List<Item> carrito, Integer idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado."));

        Item itemExistente = buscarItem(carrito, idProducto);
        int cantidad = 1;

        if (itemExistente != null) {
            int nuevaCantidad = itemExistente.getCantidad() + cantidad;
            if (nuevaCantidad > producto.getExistencias()) {
                throw new RuntimeException("Stock insuficiente para agregar " + cantidad + " unidades.");
            }
            itemExistente.setCantidad(nuevaCantidad);
        } else {
            if (cantidad > producto.getExistencias()) {
                throw new RuntimeException("Stock insuficiente para agregar " + cantidad + " unidades.");
            }
            Item nuevoItem = new Item();
            nuevoItem.setProducto(producto);
            nuevoItem.setCantidad(cantidad);
            //Se captura el precio actual del producto
            nuevoItem.setPrecioHistorico(producto.getPrecio());
            carrito.add(nuevoItem);
        }
    }

    public Item buscarItem(List<Item> carrito, Integer idProducto) {
        if (carrito == null) {
            return null;
        }
        return carrito.stream()
                .filter(item -> item.getProducto().getIdProducto().equals(idProducto))
                .findFirst()
                .orElse(null);
    }

    public void eliminarItem(List<Item> carrito, Integer idProducto) {
        carrito.removeIf(item -> item.getProducto().getIdProducto().equals(idProducto));
    }

    public void actualizarCantidad(List<Item> carrito, Integer idProducto, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(carrito, idProducto);
            return;
        }
        Item item = buscarItem(carrito, idProducto);
        if (item != null) {
            //Se consultan las existencias actuales en la base de datos
            Optional<Producto> productoOpt = productoRepository.findById(idProducto);
            int existencias = productoOpt.isPresent() ? productoOpt.get().getExistencias() : 0;
            if (nuevaCantidad > existencias) {
                throw new RuntimeException("No hay suficiente stock disponible.");
            }
            item.setCantidad(nuevaCantidad);
        }
    }

    public int contarUnidades(List<Item> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            return 0;
        }
        return carrito.stream().mapToInt(Item::getCantidad).sum();
    }

    public BigDecimal calcularTotal(List<Item> carrito) {
        return carrito.stream()
                .map(Item::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void limpiarCarrito(HttpSession session) {
        List<Item> carrito = obtenerCarrito(session);
        carrito.clear();
        guardarCarrito(session, carrito);
    }

    //Crea la factura, sus ventas y descuenta las existencias en una sola transacción
    @Transactional
    public Factura procesarCompra(List<Item> carrito, Usuario usuario) {
        if (carrito == null || carrito.isEmpty()) {
            throw new RuntimeException("El carrito está vacío para procesar la compra.");
        }

        //1. Crear y persistir la factura
        Factura factura = new Factura();
        factura.setUsuario(usuario);
        factura.setFecha(LocalDateTime.now());
        factura.setTotal(calcularTotal(carrito));
        factura.setEstado(EstadoFactura.Pagada);
        factura.setFechaCreacion(LocalDateTime.now());
        factura.setFechaModificacion(LocalDateTime.now());
        factura = facturaRepository.save(factura);

        //2. Crear las líneas de venta y actualizar las existencias
        for (Item item : carrito) {
            //Doble chequeo de existencias antes de guardar
            Producto producto = productoRepository.findById(item.getProducto().getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado."));
            if (item.getCantidad() > producto.getExistencias()) {
                throw new RuntimeException("Fallo en la compra: El producto " + producto.getDescripcion() + " ya no tiene suficiente stock.");
            }

            Venta venta = new Venta();
            venta.setFactura(factura);
            venta.setProducto(producto);
            venta.setPrecioHistorico(item.getPrecioHistorico());
            venta.setCantidad(item.getCantidad());
            venta.setFechaCreacion(LocalDateTime.now());
            venta.setFechaModificacion(LocalDateTime.now());
            ventaRepository.save(venta);

            producto.setExistencias(producto.getExistencias() - item.getCantidad());
            productoRepository.save(producto);
        }

        //El controller se encarga de limpiar el carrito de la sesión
        return factura;
    }
}
