package bo.sanmartin.whatsapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordatorioRequestDto {
    private Long socioId;  // Cambiar a clienteId en lugar de socioId
    private String mensaje;
}