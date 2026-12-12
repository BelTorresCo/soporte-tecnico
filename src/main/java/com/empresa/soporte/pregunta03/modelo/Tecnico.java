package com.empresa.soporte.pregunta03.modelo;

import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tecnico")
public class Tecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Especialidad especialidad;

    @Column(nullable = false)
    private boolean activo = true;

    protected Tecnico() {
    }

    public Tecnico(String nombre, Especialidad especialidad, boolean activo) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.activo = activo;
    }

    /** Puede recibir una asignación: está activo y su especialidad atiende el tipo de servicio. */
    public boolean puedeAtender(TipoServicio tipo) {
        return activo && especialidad.atiende(tipo);
    }

    public Long getId() {
        return id;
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
