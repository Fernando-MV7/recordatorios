package bo.sanmartin.whatsapp.repository;

import bo.sanmartin.whatsapp.model.RegistroEnvio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RegistroEnvioRepository extends JpaRepository<RegistroEnvio, Long> {
    
    /**
     * Encuentra todos los registros ordenados por fecha descendente
     */
    List<RegistroEnvio> findAllByOrderByFechaDesc();
    
    /**
     * Encuentra registros por rango de fechas
     */
    List<RegistroEnvio> findByFechaBetweenOrderByFechaDesc(
            LocalDateTime fechaInicio, 
            LocalDateTime fechaFin
    );
    
    /**
     * Encuentra registros por cliente
     */
    List<RegistroEnvio> findBySocioIdOrderByFechaDesc(Long socioId);
    
    /**
     * Cuenta registros por estado
     */
    long countByEstado(String estado);
    
    /**
     * Encuentra registros por estado
     */
    List<RegistroEnvio> findByEstadoOrderByFechaDesc(String estado);
}