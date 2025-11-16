// whatsapp-service.js - Servicio WhatsApp GRATUITO (Versión corregida)
const { default: makeWASocket, DisconnectReason, useMultiFileAuthState, fetchLatestBaileysVersion } = require('@whiskeysockets/baileys');
const express = require('express');
const bodyParser = require('body-parser');
const QRCode = require('qrcode');
const pino = require('pino');

const app = express();
app.use(bodyParser.json());

let sock;
let qrCodeData = null;
let isConnected = false;
let isConnecting = false;

// Configuración
const PORT = 3000;

// Logger silencioso
const logger = pino({ level: 'silent' });

// Función para iniciar WhatsApp
async function connectToWhatsApp() {
    if (isConnecting) {
        console.log('⏳ Ya hay una conexión en proceso...');
        return;
    }

    isConnecting = true;

    try {
        const { state, saveCreds } = await useMultiFileAuthState('auth_info_baileys');
        const { version } = await fetchLatestBaileysVersion();
        
        sock = makeWASocket({
            auth: state,
            logger,
            browser: ['Sistema de Socios', 'Chrome', '1.0.0'],
            version,
            // Removemos printQRInTerminal porque está deprecado
        });

        sock.ev.on('connection.update', async (update) => {
            const { connection, lastDisconnect, qr } = update;
            
            if (qr) {
                qrCodeData = qr;
                console.log('\n✅ Código QR generado!');
                console.log('📱 Ve a: http://localhost:3000/qr para ver el código QR\n');
            }

            if (connection === 'close') {
                isConnecting = false;
                const statusCode = lastDisconnect?.error?.output?.statusCode;
                const shouldReconnect = statusCode !== DisconnectReason.loggedOut;
                
                console.log(`❌ Conexión cerrada. Código: ${statusCode}`);
                console.log(`🔄 ¿Reconectar?: ${shouldReconnect}`);
                
                isConnected = false;
                
                if (shouldReconnect) {
                    // Esperar 3 segundos antes de reconectar
                    setTimeout(() => {
                        console.log('🔄 Intentando reconectar...');
                        connectToWhatsApp();
                    }, 3000);
                } else {
                    console.log('❌ Sesión cerrada. Por favor elimina auth_info_baileys y escanea el QR nuevamente.');
                }
            } else if (connection === 'open') {
                console.log('✅ WhatsApp conectado exitosamente!');
                isConnected = true;
                isConnecting = false;
                qrCodeData = null;
            }
        });

        sock.ev.on('creds.update', saveCreds);

    } catch (error) {
        isConnecting = false;
        console.error('❌ Error al conectar:', error.message);
        
        // Reintentar después de 5 segundos
        setTimeout(() => {
            console.log('🔄 Reintentando conexión...');
            connectToWhatsApp();
        }, 5000);
    }
}

// Función para enviar mensaje
async function enviarMensaje(numero, mensaje) {
    if (!isConnected || !sock) {
        throw new Error('WhatsApp no está conectado. Por favor escanea el código QR en http://localhost:3000/qr');
    }

    // Formatear número para Bolivia
    let numeroFormateado = numero.replace(/[^0-9]/g, '');
    
    // Agregar código de país si no lo tiene
    if (!numeroFormateado.startsWith('591')) {
        numeroFormateado = '591' + numeroFormateado;
    }
    
    // Formato de WhatsApp
    const numeroWhatsApp = numeroFormateado + '@s.whatsapp.net';
    
    try {
        await sock.sendMessage(numeroWhatsApp, { text: mensaje });
        console.log(`✅ Mensaje enviado a ${numero}`);
        return {
            success: true,
            numeroDestino: numero,
            mensaje: 'Mensaje enviado correctamente'
        };
    } catch (error) {
        console.error(`❌ Error al enviar mensaje a ${numero}:`, error.message);
        throw error;
    }
}

// ========================================
// ENDPOINTS DE LA API
// ========================================

// Página principal
app.get('/', (req, res) => {
    res.json({
        service: 'WhatsApp Service (Gratuito)',
        version: '2.0.0',
        connected: isConnected,
        connecting: isConnecting,
        endpoints: {
            qr: 'GET /qr - Ver código QR',
            status: 'GET /status - Estado de conexión',
            enviarMensaje: 'POST /enviar-mensaje - Enviar mensaje',
            reset: 'POST /reset - Resetear conexión'
        }
    });
});

// Mostrar código QR en el navegador
app.get('/qr', async (req, res) => {
    if (!qrCodeData) {
        return res.send(`
            <html>
                <head>
                    <title>WhatsApp QR Code</title>
                    <meta http-equiv="refresh" content="3">
                    <style>
                        body { 
                            font-family: Arial, sans-serif; 
                            text-align: center; 
                            padding: 50px;
                            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        }
                        .container {
                            background: white;
                            padding: 30px;
                            border-radius: 15px;
                            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
                            max-width: 500px;
                            margin: 0 auto;
                        }
                        h1 { color: #25D366; margin-bottom: 20px; }
                        .status { 
                            padding: 15px; 
                            border-radius: 10px;
                            margin: 20px 0;
                            font-size: 16px;
                        }
                        .connected { background: #d4edda; color: #155724; border: 2px solid #c3e6cb; }
                        .waiting { background: #fff3cd; color: #856404; border: 2px solid #ffeaa7; }
                        .connecting { background: #d1ecf1; color: #0c5460; border: 2px solid #bee5eb; }
                        .emoji { font-size: 48px; margin: 20px 0; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h1>📱 WhatsApp Service</h1>
                        ${isConnected ? 
                            '<div class="emoji">✅</div><div class="status connected"><strong>¡Conectado!</strong><br>El servicio está listo para enviar mensajes</div>' : 
                            isConnecting ?
                            '<div class="emoji">🔄</div><div class="status connecting"><strong>Conectando...</strong><br>Generando código QR</div>' :
                            '<div class="emoji">⏳</div><div class="status waiting"><strong>Esperando conexión</strong><br>Esta página se actualizará automáticamente</div>'
                        }
                        <div style="margin-top: 20px; color: #666; font-size: 14px;">
                            ${isConnected ? 'Servicio activo' : 'Actualizando cada 3 segundos...'}
                        </div>
                    </div>
                </body>
            </html>
        `);
    }

    try {
        const qrImage = await QRCode.toDataURL(qrCodeData);
        res.send(`
            <html>
                <head>
                    <title>Escanear QR - WhatsApp</title>
                    <style>
                        body { 
                            font-family: Arial, sans-serif; 
                            text-align: center; 
                            padding: 50px;
                            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        }
                        .container {
                            background: white;
                            padding: 40px;
                            border-radius: 15px;
                            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
                            max-width: 500px;
                            margin: 0 auto;
                        }
                        h1 { color: #25D366; margin-bottom: 10px; }
                        .subtitle { color: #666; margin-bottom: 30px; }
                        img { 
                            border: 3px solid #25D366; 
                            border-radius: 15px;
                            margin: 20px 0;
                            box-shadow: 0 5px 20px rgba(37, 211, 102, 0.3);
                        }
                        .instructions {
                            background: #f8f9fa;
                            padding: 20px;
                            border-radius: 10px;
                            margin: 20px 0;
                            text-align: left;
                            border-left: 4px solid #25D366;
                        }
                        .instructions ol {
                            margin: 10px 0;
                            padding-left: 20px;
                        }
                        .instructions li {
                            margin: 10px 0;
                            line-height: 1.6;
                        }
                        .footer {
                            color: #666;
                            font-size: 14px;
                            margin-top: 20px;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h1>📱 Escanear Código QR</h1>
                        <p class="subtitle">Vincula tu WhatsApp con el sistema</p>
                        <img src="${qrImage}" alt="QR Code" width="300" />
                        <div class="instructions">
                            <strong>📋 Instrucciones:</strong>
                            <ol>
                                <li>Abre <strong>WhatsApp</strong> en tu teléfono (79430777)</li>
                                <li>Ve a <strong>Configuración</strong> ⚙️</li>
                                <li>Toca <strong>Dispositivos vinculados</strong> 📱</li>
                                <li>Toca <strong>Vincular un dispositivo</strong></li>
                                <li>Escanea este código QR con tu cámara</li>
                            </ol>
                        </div>
                        <p class="footer">⏱️ Esta página se actualizará automáticamente al conectar</p>
                    </div>
                    <script>
                        setTimeout(() => window.location.reload(), 5000);
                    </script>
                </body>
            </html>
        `);
    } catch (error) {
        res.status(500).send('Error generando QR: ' + error.message);
    }
});

// Verificar estado de conexión
app.get('/status', (req, res) => {
    res.json({
        connected: isConnected,
        connecting: isConnecting,
        hasQR: qrCodeData !== null,
        message: isConnected ? 'WhatsApp conectado' : isConnecting ? 'Conectando...' : 'WhatsApp no conectado'
    });
});

// Enviar mensaje (endpoint principal)
app.post('/enviar-mensaje', async (req, res) => {
    const { numero, mensaje } = req.body;

    if (!numero || !mensaje) {
        return res.status(400).json({
            success: false,
            error: 'Se requiere número y mensaje'
        });
    }

    try {
        const result = await enviarMensaje(numero, mensaje);
        res.json({
            success: true,
            data: result,
            timestamp: new Date().toISOString()
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message,
            connected: isConnected
        });
    }
});

// Resetear conexión (eliminar sesión)
app.post('/reset', (req, res) => {
    const fs = require('fs');
    const path = require('path');
    
    try {
        const authPath = path.join(__dirname, 'auth_info_baileys');
        
        if (fs.existsSync(authPath)) {
            fs.rmSync(authPath, { recursive: true, force: true });
            console.log('🗑️ Sesión eliminada');
        }
        
        isConnected = false;
        qrCodeData = null;
        
        // Reconectar
        setTimeout(() => {
            connectToWhatsApp();
        }, 1000);
        
        res.json({
            success: true,
            message: 'Sesión reseteada. Ve a /qr para escanear nuevamente.'
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            error: error.message
        });
    }
});

// Iniciar servidor
app.listen(PORT, () => {
    console.log('\n╔═══════════════════════════════════════════════════════╗');
    console.log('║   🚀 Servicio WhatsApp GRATUITO - Iniciado            ║');
    console.log('╚═══════════════════════════════════════════════════════╝\n');
    console.log(`📡 Servidor corriendo en: http://localhost:${PORT}`);
    console.log(`📱 Ver código QR en: http://localhost:${PORT}/qr`);
    console.log(`📊 Estado: http://localhost:${PORT}/status`);
    console.log(`🔄 Resetear: POST http://localhost:${PORT}/reset\n`);
    console.log('⏳ Conectando a WhatsApp...\n');
    
    connectToWhatsApp();
});

// Manejo de cierre graceful
process.on('SIGINT', async () => {
    console.log('\n\n👋 Cerrando servicio...');
    if (sock) {
        await sock.logout();
    }
    process.exit(0);
});

// Manejo de errores
process.on('uncaughtException', (error) => {
    console.error('❌ Error no capturado:', error.message);
});

process.on('unhandledRejection', (error) => {
    console.error('❌ Promesa rechazada:', error.message);
});