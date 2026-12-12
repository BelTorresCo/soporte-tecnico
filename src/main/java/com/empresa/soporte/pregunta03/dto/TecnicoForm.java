package com.empresa.soporte.pregunta03.dto;

import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TecnicoForm {

    @NotBlank(message = "Ingrese el nombre del técnico.")
    @Size(max = 120, message = "Máximo 120 caracteres.")
    private String nombre;

    @NotNull(message = "Seleccione la especialidad.")
    private Especialidad especialidad;

    private boolean activo = true;

    public static TecnicoForm desde(Tecnico tecnico) {
        TecnicoForm form = new TecnicoForm();
        form.setNombre(tecnico.getNombre());
        form.setEspecialidad(tecnico.getEspecialidad());
        form.setActivo(tecnico.isActivo());
        return form;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
