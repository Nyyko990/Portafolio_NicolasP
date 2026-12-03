package Portafolio_NicolasP.service;

import Portafolio_NicolasP.domain.Factura;
import Portafolio_NicolasP.repository.FacturaRepository;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;

    public FacturaService(FacturaRepository facturaRepository) {
        this.facturaRepository = facturaRepository;
    }

    //Devuelve la factura con usuario, ventas y productos ya cargados, lista para la vista
    @Transactional(readOnly = true)
    public Factura getFacturaConVentas(Integer idFactura) {
        return facturaRepository.findByIdFacturaConDetalle(idFactura)
                .orElseThrow(() -> new NoSuchElementException("Factura con ID " + idFactura + " no encontrada."));
    }
}
