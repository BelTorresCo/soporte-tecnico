package com.empresa.soporte.pregunta01.dominio;

/**
 * Nivel de urgencia de la solicitud. Reemplaza el boolean {@code u} del código legado, que no podía
 * representar los tres niveles que exigen las nuevas reglas.
 */
public enum Prioridad {
    NORMAL,
    URGENTE,
    CRITICA;

    /** Convierte texto externo en una prioridad válida; acepta "Crítica" con tilde. */
    public static Prioridad desdeTexto(String texto) {
        return ConversorTexto.aEnum(Prioridad.class, texto, "prioridad");
    }
}
