package com.empresa.soporte.pregunta01.dominio;

/**
 * Tipos de servicio técnico. Reemplaza los textos mágicos "SOFTWARE"/"HARDWARE" del código legado:
 * con un enum, un tipo inexistente no compila; solo puede llegar como texto desde la interfaz o la API,
 * y ahí lo rechaza {@link #desdeTexto(String)}.
 */
public enum TipoServicio {
    SOFTWARE,
    HARDWARE;

    /** Convierte texto externo (formulario, API) en un tipo válido. Rechaza nulos, vacíos y desconocidos. */
    public static TipoServicio desdeTexto(String texto) {
        return ConversorTexto.aEnum(TipoServicio.class, texto, "tipo de servicio");
    }
}
