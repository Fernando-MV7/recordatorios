package bo.sanmartin.whatsapp.dto;

import bo.sanmartin.whatsapp.model.Socio;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para el módulo de RECORDATORIO
 * Solo expone los campos que necesita este módulo
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SocioRecordatorioDto {
    private Long id;
    private String nombreCompleto;  // Campo calculado
    private String telefono;
    private String email;
    private String numeroSocio;
    private String numeroCredito; 
    private BigDecimal montoPendiente;
    private LocalDate fechaVencimiento;
    private Boolean activo;
    
    // Constructor desde entidad Socio
    public SocioRecordatorioDto(Socio socio) {
        this.id = socio.getId();
        this.nombreCompleto = socio.getNombreCompleto(); // Calculado
        this.telefono = socio.getTelefono();
        this.email = socio.getEmail();
        this.numeroSocio = socio.getNumeroSocio();
        this.numeroCredito = "CRE-" + String.format("%05d", socio.getId());
        this.montoPendiente = socio.getMontoPendiente();
        this.fechaVencimiento = socio.getFechaVencimiento();
        this.activo = socio.getActivo();
    }
}