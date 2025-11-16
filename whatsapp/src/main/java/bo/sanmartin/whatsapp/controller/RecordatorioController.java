package bo.sanmartin.whatsapp.controller;

import bo.sanmartin.whatsapp.dto.RegistroEnvioDto;
import bo.sanmartin.whatsapp.dto.ApiResponseDto;
import bo.sanmartin.whatsapp.dto.RecordatorioRequestDto;
import bo.sanmartin.whatsapp.dto.RecordatorioResponseDto;
import bo.sanmartin.whatsapp.dto.SocioRecordatorioDto;
import bo.sanmartin.whatsapp.model.RegistroEnvio;
import bo.sanmartin.whatsapp.service.RecordatorioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/recordatorios")
@CrossOrigin(origins = "*")
public class RecordatorioController {

    @Autowired
    private RecordatorioService recordatorioService;

    /**
     * Obtiene todos los socios con créditos activos
     * RETORNA: Solo los campos del DTO de recordatorio
     */
    @GetMapping("/pendientes")
    public ResponseEntity<List<SocioRecordatorioDto>> getSociosPendientes() {
        try {
            List<SocioRecordatorioDto> socios = recordatorioService.getSociosConCreditosActivos();
            return ResponseEntity.ok(socios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/enviar")
    public ResponseEntity<ApiResponseDto> enviarRecordatorio(
            @RequestBody RecordatorioRequestDto request) {
        try {
            RecordatorioResponseDto resultado = recordatorioService.enviarRecordatorioIndividual(
                    request.getSocioId(), 
                    request.getMensaje()
            );

            ApiResponseDto response = new ApiResponseDto();
            if ("ENVIADO".equals(resultado.getEstado())) {
                response.setSuccess(true);
                response.setMessage("Recordatorio enviado exitosamente");
                response.setData(resultado);
                return ResponseEntity.ok(response);
            } else {
                response.setSuccess(false);
                response.setMessage("No se pudo enviar el recordatorio");
                response.setData(resultado);
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            ApiResponseDto response = new ApiResponseDto();
            response.setSuccess(false);
            response.setMessage("Error al enviar recordatorio: " + e.getMessage());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/automatico")
    public ResponseEntity<ApiResponseDto> ejecutarAutomatico() {
        try {
            int enviados = recordatorioService.enviarRecordatoriosAutomaticos();
            
            ApiResponseDto response = new ApiResponseDto();
            response.setSuccess(true);
            response.setMessage(String.format("Se enviaron %d recordatorios exitosamente", enviados));
            response.setData(enviados);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ApiResponseDto response = new ApiResponseDto();
            response.setSuccess(false);
            response.setMessage("Error en envío automático: " + e.getMessage());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/reporte")
    public ResponseEntity<List<RegistroEnvioDto>> getReporteEnvios(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {
        try {
            List<RegistroEnvioDto> reporte;

            if (fechaInicio != null && fechaFin != null) {
                LocalDate inicio = LocalDate.parse(fechaInicio);
                LocalDate fin = LocalDate.parse(fechaFin);
                reporte = recordatorioService.getReportePorFechas(inicio, fin);
            } else {
                reporte = recordatorioService.getReporteCompleto();
            }

            return ResponseEntity.ok(reporte);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @GetMapping("/historial/{socioId}")
    public ResponseEntity<List<RegistroEnvioDto>> getHistorialSocio(
            @PathVariable Long socioId) {
        try {
            List<RegistroEnvioDto> historial = recordatorioService.getHistorialSocio(socioId);
            return ResponseEntity.ok(historial);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @GetMapping("/estadisticas")
    public ResponseEntity<?> getEstadisticas() {
        try {
            var stats = recordatorioService.getEstadisticas();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}