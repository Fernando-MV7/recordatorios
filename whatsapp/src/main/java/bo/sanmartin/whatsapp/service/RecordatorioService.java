package bo.sanmartin.whatsapp.service;

import bo.sanmartin.whatsapp.model.Socio;
import bo.sanmartin.whatsapp.dto.SocioConCreditoDto;
import bo.sanmartin.whatsapp.dto.ApiResponseDto;
import bo.sanmartin.whatsapp.dto.RecordatorioRequestDto;
import bo.sanmartin.whatsapp.dto.RecordatorioResponseDto;
import bo.sanmartin.whatsapp.dto.RegistroEnvioDto;
import bo.sanmartin.whatsapp.dto.SocioRecordatorioDto;
import bo.sanmartin.whatsapp.model.RegistroEnvio;
import bo.sanmartin.whatsapp.repository.SocioRepository;
import bo.sanmartin.whatsapp.repository.CreditoRepository;
import bo.sanmartin.whatsapp.repository.RegistroEnvioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecordatorioService {

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private CreditoRepository creditoRepository;

    @Autowired
    private RegistroEnvioRepository registroEnvioRepository;

    @Autowired
    private WhatsAppService whatsAppService;

    /**
     * Obtiene todos los socios con créditos activos
     */
    public List<SocioRecordatorioDto> getSociosConCreditosActivos() {
        return socioRepository.findSociosConCreditosActivos()
                .stream()
                .map(SocioRecordatorioDto::new)
                .collect(Collectors.toList());
    }

    /**
     * Envía recordatorio individual
     */
    public RecordatorioResponseDto enviarRecordatorioIndividual(Long socioId, String mensaje) {
        try {
            Socio socio = socioRepository.findById(socioId)
                    .orElseThrow(() -> new RuntimeException("Socio no encontrado"));

            boolean enviado = whatsAppService.enviarMensaje(socio.getTelefono(), mensaje);

            RegistroEnvio registro = new RegistroEnvio();
            registro.setSocio(socio);
            registro.setNumeroSocio(socio.getNumeroSocio());
            registro.setNombre(socio.getNombreCompleto());
            registro.setTelefono(socio.getTelefono());
            registro.setFecha(LocalDateTime.now());
            registro.setTipoMensaje("WhatsApp");
            registro.setMontoPendiente(socio.getMontoPendiente());
            registro.setMensaje(mensaje);
            registro.setEstado(enviado ? "ENVIADO" : "ERROR");

            RegistroEnvio guardado = registroEnvioRepository.save(registro);

            return new RecordatorioResponseDto(
                    guardado.getId(),
                    socio.getNumeroSocio(),
                    socio.getNombreCompleto(),
                    socio.getEmail(),
                    socio.getTelefono(),
                    guardado.getEstado()
            );

        } catch (Exception e) {
            RegistroEnvio error = new RegistroEnvio();
            error.setNombre("Error");
            error.setTelefono("N/A");
            error.setFecha(LocalDateTime.now());
            error.setEstado("ERROR");
            error.setMensaje(mensaje);
            error.setErrorDetalle(e.getMessage());
            RegistroEnvio guardado = registroEnvioRepository.save(error);

            return new RecordatorioResponseDto(
                    guardado.getId(),
                    "N/A",
                    "Error",
                    "N/A",
                    "N/A",
                    "ERROR"
            );
        }
    }

    /**
     * Envíos automáticos
     */
    public int enviarRecordatoriosAutomaticos() {
        List<SocioRecordatorioDto> socios = getSociosConCreditosActivos();
        int enviados = 0;

        String mensaje = """
                📢 RECORDATORIO DE CUOTA

                Estimado socio, le recordamos que su próxima cuota está por vencer.

                Por favor realice su aporte a la brevedad posible.

                ¡Gracias por su puntualidad! 💙
                """;

        for (SocioRecordatorioDto socio : socios) {
            try {
                RecordatorioResponseDto r = enviarRecordatorioIndividual(socio.getId(), mensaje);
                if ("ENVIADO".equals(r.getEstado())) enviados++;
            } catch (Exception ignored) {}
        }

        return enviados;
    }

    /**
     * Reporte completo (DTO)
     */
    public List<RegistroEnvioDto> getReporteCompleto() {
        return registroEnvioRepository.findAllByOrderByFechaDesc()
                .stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    /**
     * Reporte filtrado (DTO)
     */
    public List<RegistroEnvioDto> getReportePorFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime ini = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);

        return registroEnvioRepository.findByFechaBetweenOrderByFechaDesc(ini, fin)
                .stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    /**
     * Historial por socio (DTO)
     */
    public List<RegistroEnvioDto> getHistorialSocio(Long socioId) {
        return registroEnvioRepository.findBySocioIdOrderByFechaDesc(socioId)
                .stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    /**
     * Estadísticas
     */
    public Map<String, Object> getEstadisticas() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEnviados", registroEnvioRepository.countByEstado("ENVIADO"));
        stats.put("totalErrores", registroEnvioRepository.countByEstado("ERROR"));
        stats.put("totalPendientes", registroEnvioRepository.countByEstado("PENDIENTE"));
        long total = registroEnvioRepository.count();
        stats.put("totalRegistros", total);
        return stats;
    }

    /**
     * Conversión a DTO
     */
    private RegistroEnvioDto convertirADto(RegistroEnvio r) {
        RegistroEnvioDto dto = new RegistroEnvioDto();
        dto.setId(r.getId());
        dto.setNumeroSocio(r.getNumeroSocio());
        dto.setNombre(r.getNombre());
        dto.setTelefono(r.getTelefono());
        dto.setFecha(r.getFecha());
        dto.setEstado(r.getEstado());
        dto.setTipoMensaje(r.getTipoMensaje());
        dto.setMontoPendiente(r.getMontoPendiente());
        dto.setMensaje(r.getMensaje());
        return dto;
    }
}
