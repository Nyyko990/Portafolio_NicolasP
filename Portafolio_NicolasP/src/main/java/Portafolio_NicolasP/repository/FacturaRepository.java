package Portafolio_NicolasP.repository;

import Portafolio_NicolasP.domain.Factura;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Integer> {

    //Consulta que carga la factura con su usuario, sus ventas y los productos de esas ventas en un solo acceso
    @Query("SELECT f FROM Factura f "
            + "LEFT JOIN FETCH f.usuario u "
            + "LEFT JOIN FETCH f.ventas v "
            + "LEFT JOIN FETCH v.producto p "
            + "WHERE f.idFactura = :idFactura")
    public Optional<Factura> findByIdFacturaConDetalle(@Param("idFactura") Integer idFactura);
}
