package bo.sanmartin.whatsapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SocioConCreditoDto {
    private Long numeroSocio;
    private String nombreCompleto;
    private String telefono;
    private String email;
    private String numeroCredito;
    private BigDecimal montoPendiente;
    private LocalDate fechaVencimiento;
    private Boolean activo;
}