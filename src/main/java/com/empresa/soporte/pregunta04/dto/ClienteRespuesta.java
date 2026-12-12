package com.empresa.soporte.pregunta04.dto;

import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta03.modelo.Cliente;

public record ClienteRespuesta(Long id, String nombre, String documento, String correo, TipoCliente tipo) {

    public static ClienteRespuesta de(Cliente c) {
        return new ClienteRespuesta(c.getId(), c.getNombre(), c.getDocumento(), c.getCorreo(), c.getTipo());
    }
}
