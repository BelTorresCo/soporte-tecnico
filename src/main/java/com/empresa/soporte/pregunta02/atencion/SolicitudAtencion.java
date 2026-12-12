package com.empresa.soporte.pregunta02.atencion;

import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Rol "Context" del patrón State y "Subject" concreto del Observer.
 *
 * <p>Delega cada cambio en su estado actual; si el estado lo acepta, adopta el estado siguiente y
 * publica UN evento. Si el estado lo rechaza, la excepción sale antes de modificar nada, por lo
 * que no se emite evento. {@code synchronized} impide que dos cambios simultáneos sobre la misma
 * solicitud partan del mismo estado y emitan eventos duplicados.
 */
public class SolicitudAtencion {

    private final String id;
    private final String cliente;
    private final DesgloseCosto costo;
    private final PublicadorEventos publicador;
    private final Clock reloj;

    private EstadoSolicitud estado;
    private String tecnico;
    private String diagnostico;
    private String motivoCancelacion;

    private SolicitudAtencion(String id, String cliente, DesgloseCosto costo, EstadoSolicitud estado,
                              String tecnico, PublicadorEventos publicador, Clock reloj) {
        this.id = Objects.requireNonNull(id, "id");
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.costo = Objects.requireNonNull(costo, "costo");
        this.estado = Objects.requireNonNull(estado, "estado");
        this.tecnico = tecnico;
        this.publicador = Objects.requireNonNull(publicador, "publicador");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    /** Solicitud nueva en REGISTRADA. Registrar no es una transición, así que no emite evento. */
    public static SolicitudAtencion registrar(String id, String cliente, DesgloseCosto costo,
                                              PublicadorEventos publicador, Clock reloj) {
        return new SolicitudAtencion(id, cliente, costo, new Registrada(), null, publicador, reloj);
    }

    /** Reconstruye una solicitud ya guardada (por ejemplo, leída de la base de datos en la pregunta 03). */
    public static SolicitudAtencion reconstruir(String id, String cliente, DesgloseCosto costo, EstadoNombre estado,
                                                String tecnico, PublicadorEventos publicador, Clock reloj) {
        return new SolicitudAtencion(id, cliente, costo, FabricaEstados.crear(estado), tecnico, publicador, reloj);
    }

    /** Punto único de cambio de estado (lo usará la API: estado destino + datos requeridos). */
    public synchronized EventoCambioEstado cambiarEstado(EstadoNombre destino, DatosTransicion datos) {
        DatosTransicion datosRecibidos = datos != null ? datos : DatosTransicion.vacios();
        EstadoNombre anterior = estado.nombre();

        ResultadoTransicion resultado = estado.transicionar(this, destino, datosRecibidos);
        estado = resultado.siguiente();

        EventoCambioEstado evento = new EventoCambioEstado(UUID.randomUUID().toString(), id, anterior,
                estado.nombre(), LocalDateTime.now(reloj), cliente, resultado.detalle(), costo.total());
        publicador.publicar(evento);
        return evento;
    }

    // Atajos legibles para cada transición de la matriz.

    public EventoCambioEstado asignar(String tecnico) {
        return cambiarEstado(EstadoNombre.ASIGNADA, DatosTransicion.conTecnico(tecnico));
    }

    public EventoCambioEstado iniciarAtencion() {
        return cambiarEstado(EstadoNombre.EN_ATENCION, DatosTransicion.vacios());
    }

    public EventoCambioEstado ponerEnEspera(String motivo) {
        return cambiarEstado(EstadoNombre.EN_ESPERA, DatosTransicion.conMotivo(motivo));
    }

    public EventoCambioEstado reanudar(String observacion) {
        return cambiarEstado(EstadoNombre.EN_ATENCION, DatosTransicion.conObservacion(observacion));
    }

    public EventoCambioEstado resolver(String diagnostico) {
        return cambiarEstado(EstadoNombre.RESUELTA, DatosTransicion.conDiagnostico(diagnostico));
    }

    public EventoCambioEstado cancelar(String motivo) {
        return cambiarEstado(EstadoNombre.CANCELADA, DatosTransicion.conMotivo(motivo));
    }

    // Consultas.

    public String id() {
        return id;
    }

    public String cliente() {
        return cliente;
    }

    public DesgloseCosto costo() {
        return costo;
    }

    public synchronized EstadoNombre estado() {
        return estado.nombre();
    }

    public synchronized Set<EstadoNombre> destinosPermitidos() {
        return estado.destinosPermitidos();
    }

    public synchronized String tecnico() {
        return tecnico;
    }

    public synchronized String diagnostico() {
        return diagnostico;
    }

    public synchronized String motivoCancelacion() {
        return motivoCancelacion;
    }

    // Modificaciones reservadas a los estados (visibilidad de paquete).

    void registrarTecnico(String tecnico) {
        this.tecnico = tecnico;
    }

    void registrarDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    void registrarMotivoCancelacion(String motivo) {
        this.motivoCancelacion = motivo;
    }
}
