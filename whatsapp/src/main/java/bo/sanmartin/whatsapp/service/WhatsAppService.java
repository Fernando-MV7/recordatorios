package bo.sanmartin.whatsapp.service;

import org.springframework.stereotype.Service;

@Service
public class WhatsAppService {

    public boolean enviarMensaje(String telefono, String mensaje) {
        // 🔹 Por ahora solo simula el envío (no usa API real)
        System.out.println("📲 Enviando mensaje a " + telefono + ": " + mensaje);
        return true; // simula que el mensaje se envió correctamente
    }
}
