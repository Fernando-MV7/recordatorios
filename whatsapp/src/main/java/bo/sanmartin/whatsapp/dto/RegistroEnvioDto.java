package bo.sanmartin.whatsapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistroEnvioDto {
    private Long id ;
    private String numeroSocio;
    private String nombre;
    private String telefono;
    private LocalDateTime fecha;
    private String estado;
    private String tipoMensaje;
    private BigDecimal montoPendiente;
    private String mensaje;

}