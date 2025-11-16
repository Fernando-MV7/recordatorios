package bo.sanmartin.whatsapp.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad completa - representa la tabla socios en PostgreSQL
 * Esta clase NO se expone directamente a los controllers
 */
@Entity
@Table(name = "socios")
@Data
public class Socio {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // CAMPOS PARA NOTIFICACIONES
    @Column(nullable = false)
    private String nombre;
    
    @Column(nullable = false)
    private String apellido;
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String telefono;
    
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;
    
    // CAMPOS PARA RECORDATORIO
    @Column(name = "numero_socio", unique = true)
    private String numeroSocio;
    
    @Column(name = "monto_pendiente")
    private BigDecimal montoPendiente = BigDecimal.ZERO;
    
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;
    
    // CAMPOS COMUNES
    @Column(nullable = false)
    private Boolean activo = true;
    
    @Column(name = "created_at")
    private LocalDate createdAt;
    
    @Column(name = "updated_at")
    private LocalDate updatedAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (activo == null) activo = true;
        if (montoPendiente == null) montoPendiente = BigDecimal.ZERO;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }
    
    // Método helper
    public String getNombreCompleto() {
        if (nombre == null && apellido == null) return "";
        if (nombre == null) return apellido;
        if (apellido == null) return nombre;
        return nombre + " " + apellido;
    }
}