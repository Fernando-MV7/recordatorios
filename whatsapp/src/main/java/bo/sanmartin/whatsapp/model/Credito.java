package bo.sanmartin.whatsapp.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "creditos")
@Data
public class Credito {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long numeroSocio;
    
    @ManyToOne
    @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;
    
    @Column(name = "numero_credito", unique = true)
    private String numeroCredito;
    
    @Column(nullable = false)
    private BigDecimal monto;
    
    @Column(name = "monto_pendiente")
    private BigDecimal montoPendiente;
    
    @Column(nullable = false)
    private String estado; 
    
    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;
    
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;
    
    @Column(name = "tasa_interes")
    private BigDecimal tasaInteres;
    
    @Column(name = "plazo_meses")
    private Integer plazoMeses;
}