package com.empresa.soporte.pregunta01.dominio;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;

/** Conversión común texto -> enum (una sola implementación para todos los catálogos: DRY). */
final class ConversorTexto {

    private ConversorTexto() {
    }

    static <E extends Enum<E>> E aEnum(Class<E> tipo, String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new SolicitudInvalidaException("Dato obligatorio: " + campo + ".");
        }
        String normalizado = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        return Arrays.stream(tipo.getEnumConstants())
                .filter(valor -> valor.name().equals(normalizado))
                .findFirst()
                .orElseThrow(() -> new SolicitudInvalidaException(
                        "Valor no válido para " + campo + ": '" + texto + "'. Permitidos: "
                                + Arrays.toString(tipo.getEnumConstants()) + "."));
    }
}
