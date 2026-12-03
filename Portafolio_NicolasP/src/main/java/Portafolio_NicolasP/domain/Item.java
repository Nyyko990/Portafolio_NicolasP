package Portafolio_NicolasP.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

//Línea del carrito de compras, vive en la sesión y no se persiste
@Data
public class Item implements Serializable {

    //Se recomienda añadir un serialVersionUID
    private static final long serialVersionUID = 1L;

    //Producto ya cargado de la base de datos
    private Producto producto;

    //Cantidad deseada por el usuario
    private int cantidad;

    //Precio del producto cuando se agregó al carrito
    private BigDecimal precioHistorico;

    //Calcula el subtotal de la línea
    public BigDecimal getSubTotal() {
        return precioHistorico.multiply(new BigDecimal(cantidad));
    }
}
