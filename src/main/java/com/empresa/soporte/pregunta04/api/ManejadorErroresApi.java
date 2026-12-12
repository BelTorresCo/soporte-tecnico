package com.empresa.soporte.pregunta04.api;

import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta02.atencion.DatosTransicionInvalidosException;
import com.empresa.soporte.pregunta02.atencion.TransicionNoPermitidaException;
import com.empresa.soporte.pregunta03.excepcion.ReglaNegocioException;
import com.empresa.soporte.pregunta04.idempotencia.ClaveReutilizadaException;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Respuestas de error JSON uniformes para la API: {estado, error, mensaje, detalles, fecha}. */
@RestControllerAdvice(basePackageClasses = ManejadorErroresApi.class)
public class ManejadorErroresApi {

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, Object>> reglaNegocio(ReglaNegocioException e) {
        HttpStatus estado = switch (e.getTipo()) {
            case NO_ENCONTRADO -> HttpStatus.NOT_FOUND;
            case CONFLICTO -> HttpStatus.CONFLICT;
            case DATOS_INVALIDOS -> HttpStatus.BAD_REQUEST;
        };
        return respuesta(estado, e.getMessage(), List.of());
    }

    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<Map<String, Object>> solicitudInvalida(SolicitudInvalidaException e) {
        return respuesta(HttpStatus.BAD_REQUEST, "Datos de la solicitud inválidos.", e.getErrores());
    }

    @ExceptionHandler(DatosTransicionInvalidosException.class)
    public ResponseEntity<Map<String, Object>> datosTransicion(DatosTransicionInvalidosException e) {
        return respuesta(HttpStatus.BAD_REQUEST, e.getMessage(), List.of());
    }

    @ExceptionHandler(TransicionNoPermitidaException.class)
    public ResponseEntity<Map<String, Object>> transicion(TransicionNoPermitidaException e) {
        return respuesta(HttpStatus.CONFLICT, e.getMessage(), List.of());
    }

    @ExceptionHandler(ClaveReutilizadaException.class)
    public ResponseEntity<Map<String, Object>> claveReutilizada(ClaveReutilizadaException e) {
        return respuesta(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage(), List.of());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> concurrencia(OptimisticLockingFailureException e) {
        return respuesta(HttpStatus.CONFLICT, "Otro usuario modificó el recurso al mismo tiempo. Vuelva a leerlo.",
                List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integridad(DataIntegrityViolationException e) {
        return respuesta(HttpStatus.CONFLICT, "La operación viola una restricción de la base de datos.", List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException e) {
        List<String> detalles = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage()).toList();
        return respuesta(HttpStatus.BAD_REQUEST, "Hay campos inválidos.", detalles);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, Object>> peticionMalFormada(Exception e) {
        return respuesta(HttpStatus.BAD_REQUEST, "Petición mal formada: revise el JSON, los tipos y los parámetros.",
                List.of());
    }

    private static ResponseEntity<Map<String, Object>> respuesta(HttpStatus estado, String mensaje, List<String> detalles) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", estado.value());
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("detalles", detalles);
        cuerpo.put("fecha", OffsetDateTime.now().toString());
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
