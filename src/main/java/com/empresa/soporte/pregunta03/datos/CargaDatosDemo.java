package com.empresa.soporte.pregunta03.datos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Al arrancar, carga los datos de prueba si app.datos-demo=true y la base está vacía. */
@Component
@ConditionalOnProperty(name = "app.datos-demo", havingValue = "true")
public class CargaDatosDemo implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(CargaDatosDemo.class);

    private final DatosDemo datos;

    public CargaDatosDemo(DatosDemo datos) {
        this.datos = datos;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (datos.cargarSiVacia()) {
            LOG.info("Datos de prueba cargados: 12 clientes, 6 técnicos y 60 solicitudes con su historial.");
        } else {
            LOG.info("La base ya tiene datos; no se cargaron los datos de prueba.");
        }
    }
}
