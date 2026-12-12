package com.empresa.soporte.pregunta04.dto;

import java.util.List;

public record PaginaRespuesta<T>(List<T> contenido, int pagina, int tamanio, long totalElementos, int totalPaginas) {
}
