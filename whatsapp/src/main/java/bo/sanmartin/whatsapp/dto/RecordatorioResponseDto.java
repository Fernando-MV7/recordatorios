package bo.sanmartin.whatsapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordatorioResponseDto {
    private Long id;
    private String numeroSocio;
    private String nombre;
    private String email;
    private String telefono;
    private String estado;

}