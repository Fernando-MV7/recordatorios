package bo.sanmartin.whatsapp.model;

import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "registro_envios")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistroEnvio {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "socio_id")
    private Socio socio;

    @Column(name = "numero_socio")
    private String numeroSocio;
    
    @Column(nullable = false)
    private String nombre;
    
    @Column(nullable = false)
    private String telefono;
    
    @Column(nullable = false)
    private LocalDateTime fecha;
    
    @Column(nullable = false)
    private String estado; // ENVIADO, ERROR, PENDIENTE
    
    @Column(name = "tipo_mensaje")
    private String tipoMensaje;
    
    @Column(name = "monto_pendiente")
    private BigDecimal montoPendiente;
    
    @Column(length = 1000)
    private String mensaje;
    
    @Column(name = "error_detalle", length = 500)
    private String errorDetalle;
    
    @PrePersist
    protected void onCreate() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}