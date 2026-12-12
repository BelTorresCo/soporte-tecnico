package com.empresa.soporte.pregunta04.dto;

import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Tecnico;

public record TecnicoRespuesta(Long id, String nombre, Especialidad especialidad, boolean activo) {

    public static TecnicoRespuesta de(Tecnico t) {
        return new TecnicoRespuesta(t.getId(), t.getNombre(), t.getEspecialidad(), t.isActivo());
    }
}
