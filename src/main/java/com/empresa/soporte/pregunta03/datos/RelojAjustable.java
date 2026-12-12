package com.empresa.soporte.pregunta03.datos;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Reloj controlable para generar historiales con fechas reproducibles. */
final class RelojAjustable extends Clock {

    private final ZoneId zona;
    private Instant instante;

    RelojAjustable(LocalDateTime inicio, ZoneId zona) {
        this.zona = zona;
        this.instante = inicio.atZone(zona).toInstant();
    }

    void avanzar(Duration duracion) {
        instante = instante.plus(duracion);
    }

    @Override
    public ZoneId getZone() {
        return zona;
    }

    @Override
    public Clock withZone(ZoneId otraZona) {
        return new RelojAjustable(LocalDateTime.ofInstant(instante, otraZona), otraZona);
    }

    @Override
    public Instant instant() {
        return instante;
    }
}
