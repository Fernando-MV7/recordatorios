package bo.sanmartin.whatsapp.repository;

import bo.sanmartin.whatsapp.model.Credito;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditoRepository extends JpaRepository<Credito, Long> {
    
    /**
     * Encuentra créditos activos de un socio
     */
    @Query("SELECT c FROM Credito c WHERE c.socio.id = :socioId AND c.estado = 'ACTIVO'")
    List<Credito> findCreditosActivosBySocioId(@Param("socioId") Long socioId);
    
    /**
     * Encuentra todos los créditos activos
     */
    List<Credito> findByEstado(String estado);
}