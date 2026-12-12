package com.empresa.soporte.pregunta03.excepcion;

/** No se puede eliminar porque tiene solicitudes vinculadas. */
public class EliminacionRestringidaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public EliminacionRestringidaException(String mensaje) {
        super(Tipo.CONFLICTO, mensaje);
    }
}
