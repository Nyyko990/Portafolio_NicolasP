package Portafolio_NicolasP.repository;

import Portafolio_NicolasP.domain.Constante;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConstanteRepository extends JpaRepository<Constante, Integer> {

    //Consulta derivada que ubica una constante por el nombre de su atributo
    public Optional<Constante> findByAtributo(String atributo);
}
