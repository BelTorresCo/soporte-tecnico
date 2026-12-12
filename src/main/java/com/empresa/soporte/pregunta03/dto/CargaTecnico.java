package com.empresa.soporte.pregunta03.dto;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.modelo.Especialidad;

/** Solicitudes abiertas de un técnico, separadas por estado. */
public class CargaTecnico {

    private final Long id;
    private final String nombre;
    private final Especialidad especialidad;
    private final boolean activo;
    private long asignadas;
    private long enAtencion;
    private long enEspera;

    public CargaTecnico(Long id, String nombre, Especialidad especialidad, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.activo = activo;
    }

    public void sumar(EstadoNombre estado, long cantidad) {
        if (estado == EstadoNombre.ASIGNADA) {
            asignadas += cantidad;
        } else if (estado == EstadoNombre.EN_ATENCION) {
            enAtencion += cantidad;
        } else if (estado == EstadoNombre.EN_ESPERA) {
            enEspera += cantidad;
        }
    }

    public long getTotal() {
        return asignadas + enAtencion + enEspera;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public boolean isActivo() {
        return activo;
    }

    public long getAsignadas() {
        return asignadas;
    }

    public long getEnAtencion() {
        return enAtencion;
    }

    public long getEnEspera() {
        return enEspera;
    }
}
