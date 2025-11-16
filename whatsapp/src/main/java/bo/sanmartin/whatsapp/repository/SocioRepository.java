package bo.sanmartin.whatsapp.repository;

import bo.sanmartin.whatsapp.model.Socio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SocioRepository extends JpaRepository<Socio, Long> {

    @Query("""
        SELECT s FROM Socio s
        WHERE s.activo = true
        AND s.montoPendiente > 0
        AND s.fechaVencimiento IS NOT NULL
        ORDER BY s.fechaVencimiento ASC
    """)
    List<Socio> findSociosConCreditosActivos();


    /**
     * Encuentra clientes por número de socio
     */
    Socio findByNumeroSocio(String numeroSocio);
    
    /**
     * Encuentra clientes activos
     */
    List<Socio> findByActivoTrue();
    
    /**
     * Encuentra clientes por teléfono
     */
    List<Socio> findByTelefono(String telefono);
}