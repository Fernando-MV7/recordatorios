package bo.sanmartin.creditos.controller;

import bo.sanmartin.creditos.model.RegistroEnvio;
import bo.sanmartin.creditos.model.Socio;
import bo.sanmartin.creditos.repository.RegistroEnvioRepository;
import bo.sanmartin.creditos.scheduler.NotificacionScheduler;
import bo.sanmartin.creditos.service.SocioService;
import bo.sanmartin.creditos.service.WhatsAppService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/socios")
@RequiredArgsConstructor
public class SocioController {
    
    private final SocioService socioService;
    private final WhatsAppService whatsAppService;
    private final RegistroEnvioRepository registroEnvioRepository;
    private final NotificacionScheduler notificacionScheduler;
    
    @PostMapping
    public ResponseEntity<?> registrarSocio(@Valid @RequestBody Socio socio) {
        try {
            Socio nuevoSocio = socioService.registrarSocio(socio);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoSocio);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Socio>> obtenerTodosSocios() {
        return ResponseEntity.ok(socioService.obtenerTodosLosSocios());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerSocioPorId(@PathVariable Long id) {
        return socioService.obtenerSocioPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/numero/{numeroSocio}")
    public ResponseEntity<?> obtenerSocioPorNumero(@PathVariable String numeroSocio) {
        return socioService.obtenerSocioPorNumero(numeroSocio)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/activos")
    public ResponseEntity<List<Socio>> obtenerSociosActivos() {
        return ResponseEntity.ok(socioService.obtenerSociosActivos());
    }
    
    @GetMapping("/vencimiento-manana")
    public ResponseEntity<List<Socio>> obtenerSociosConVencimientoManana() {
        return ResponseEntity.ok(socioService.obtenerSociosConVencimientoManana());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarSocio(
            @PathVariable Long id, 
            @Valid @RequestBody Socio socio) {
        try {
            Socio socioActualizado = socioService.actualizarSocio(id, socio);
            return ResponseEntity.ok(socioActualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage()));
        }
    }
    
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstadoSocio(
            @PathVariable Long id, 
            @RequestParam Boolean estado) {
        try {
            socioService.cambiarEstadoSocio(id, estado);
            return ResponseEntity.ok(crearRespuestaExito("Estado actualizado correctamente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarSocio(@PathVariable Long id) {
        try {
            socioService.eliminarSocio(id);
            return ResponseEntity.ok(crearRespuestaExito("Socio eliminado correctamente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(crearRespuestaError(e.getMessage()));
        }
    }
    
    // Endpoints para mensajería
    
    @PostMapping("/{id}/enviar-recordatorio")
    public ResponseEntity<?> enviarRecordatorioManual(@PathVariable Long id) {
        return socioService.obtenerSocioPorId(id)
            .map(socio -> {
                RegistroEnvio registro = whatsAppService.enviarRecordatorioPago(socio);
                return ResponseEntity.ok(registro);
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/ejecutar-envio-programado")
    public ResponseEntity<?> ejecutarEnvioProgramadoManual() {
        notificacionScheduler.ejecutarEnvioManual();
        return ResponseEntity.ok(crearRespuestaExito("Proceso de envío iniciado"));
    }
    
    @GetMapping("/{id}/historial-envios")
    public ResponseEntity<List<RegistroEnvio>> obtenerHistorialEnvios(@PathVariable Long id) {
        List<RegistroEnvio> registros = registroEnvioRepository
            .findBySocioIdOrderByFechaEnvioDesc(id);
        return ResponseEntity.ok(registros);
    }
    
    @GetMapping("/estadisticas-envios")
    public ResponseEntity<?> obtenerEstadisticasEnvios() {
        long totalEnvios = registroEnvioRepository.count();
        long enviosExitosos = registroEnvioRepository
            .findByEstado(RegistroEnvio.EstadoEnvio.EXITOSO).size();
        long enviosFallidos = registroEnvioRepository
            .findByEstado(RegistroEnvio.EstadoEnvio.FALLIDO).size();
        
        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalEnvios", totalEnvios);
        estadisticas.put("enviosExitosos", enviosExitosos);
        estadisticas.put("enviosFallidos", enviosFallidos);
        estadisticas.put("tasaExito", totalEnvios > 0 ? 
            (enviosExitosos * 100.0 / totalEnvios) : 0);
        
        return ResponseEntity.ok(estadisticas);
    }
    
    // Métodos auxiliares
    
    private Map<String, String> crearRespuestaError(String mensaje) {
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("error", mensaje);
        return respuesta;
    }
    
    private Map<String, String> crearRespuestaExito(String mensaje) {
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("mensaje", mensaje);
        return respuesta;
    }
}