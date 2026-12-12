package com.empresa.soporte.pregunta02;

import com.empresa.soporte.pregunta02.legado.NotificadorLegacy;
import java.util.ArrayList;
import java.util.List;

/**
 * Doble de prueba: hereda de NotificadorLegacy (sin modificar la clase original) y guarda
 * cada envío en lugar de imprimirlo, para verificar qué recibe el sistema legado.
 */
class NotificadorLegacyEspia extends NotificadorLegacy {

    record Envio(String destino, String texto) {
    }

    final List<Envio> envios = new ArrayList<>();

    @Override
    public void enviar(String destino, String texto) {
        envios.add(new Envio(destino, texto));
    }
}
