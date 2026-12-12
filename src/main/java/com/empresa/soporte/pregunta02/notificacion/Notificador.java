package com.empresa.soporte.pregunta02.notificacion;

/**
 * Contrato propio de notificación (rol "Target" del patrón Adapter). El resto del sistema depende
 * solo de esta interfaz, nunca del notificador legado: cambiar de implementación (Adapter, correo,
 * SMS, doble de prueba) no exige modificar quien la usa.
 */
public interface Notificador {

    void notificar(MensajeCliente mensaje);
}
