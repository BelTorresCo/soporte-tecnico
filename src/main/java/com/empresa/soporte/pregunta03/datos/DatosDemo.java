package com.empresa.soporte.pregunta03.datos;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.PublicadorEventos;
import com.empresa.soporte.pregunta02.atencion.SolicitudAtencion;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.HistorialEstado;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.repositorio.ClienteRepository;
import com.empresa.soporte.pregunta03.repositorio.HistorialEstadoRepository;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import com.empresa.soporte.pregunta03.repositorio.TecnicoRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Datos ficticios reproducibles: 12 clientes (5 corporativos), 6 técnicos (1 inactivo) y 60
 * solicitudes repartidas en los seis estados. Usa una semilla y una fecha de inicio fijas, así que
 * siempre genera los mismos datos. Cada historial se obtiene pasando la solicitud por la máquina de
 * estados real de la Pregunta 02, por lo que es coherente con la matriz de transiciones.
 */
@Component
public class DatosDemo {

    static final long SEMILLA = 2026L;
    static final LocalDateTime INICIO = LocalDateTime.of(2026, 10, 1, 8, 0);
    static final ZoneId ZONA = ZoneId.of("America/Lima");

    private static final String[][] CLIENTES = {
        {"Comercial Andina S.A.C.", "20512345671", "sistemas@comercialandina.example.com", "CORPORATIVO"},
        {"Agroexportadora Valle Verde S.A.", "20498765432", "ti@valleverde.example.com", "CORPORATIVO"},
        {"Transportes Costa Sur S.R.L.", "20555666771", "soporte@costasur.example.com", "CORPORATIVO"},
        {"Distribuidora Huarango S.A.C.", "20601234567", "logistica@huarango.example.com", "CORPORATIVO"},
        {"Inversiones Pisco Norte E.I.R.L.", "20587412369", "gerencia@pisconorte.example.com", "CORPORATIVO"},
        {"María Fernández Quispe", "45781236", "maria.fernandez@example.com", "REGULAR"},
        {"José Ramírez Huamán", "70125489", "jose.ramirez@example.com", "REGULAR"},
        {"Lucía Mendoza Rojas", "46893215", "lucia.mendoza@example.com", "REGULAR"},
        {"Carlos Vargas Pérez", "41258796", "carlos.vargas@example.com", "REGULAR"},
        {"Rosa Chávez Flores", "72365418", "rosa.chavez@example.com", "REGULAR"},
        {"Pedro Gutiérrez Sánchez", "43698521", "pedro.gutierrez@example.com", "REGULAR"},
        {"Daniela Castro León", "47851236", "daniela.castro@example.com", "REGULAR"},
    };

    private static final Object[][] TECNICOS = {
        {"Ana Torres", Especialidad.AMBAS, true},
        {"Luis Pérez", Especialidad.SOFTWARE, true},
        {"Carla Ramos", Especialidad.HARDWARE, true},
        {"Jorge Quispe", Especialidad.SOFTWARE, true},
        {"Rosa Huamán", Especialidad.HARDWARE, true},
        {"Miguel Salas", Especialidad.AMBAS, false},
    };

    private static final String[] MOTIVOS_ESPERA = {
        "Falta repuesto: fuente de poder", "Esperando la licencia del cliente",
        "Cliente no disponible para la visita", "Pendiente de aprobación del presupuesto"};
    private static final String[] OBSERVACIONES = {
        "Llegó el repuesto", "El cliente entregó la licencia", "Se coordinó una nueva visita", "Presupuesto aprobado"};
    private static final String[] DIAGNOSTICOS = {
        "Se reinstaló el sistema operativo y se actualizaron los controladores",
        "Se reemplazó el disco duro dañado", "Se eliminó malware y se configuró el antivirus",
        "Se cambió la fuente de poder", "Se reconfiguró la red y la impresora compartida",
        "Se amplió la memoria RAM"};
    private static final String[] MOTIVOS_CANCELACION = {
        "El cliente desistió del servicio", "Solicitud duplicada",
        "El equipo se envió a garantía del fabricante", "El cliente resolvió el problema por su cuenta"};

    private final ClienteRepository clientes;
    private final TecnicoRepository tecnicos;
    private final SolicitudRepository solicitudes;
    private final HistorialEstadoRepository historial;
    private final CalculadoraCostoServicio calculadora;

    public DatosDemo(ClienteRepository clientes, TecnicoRepository tecnicos, SolicitudRepository solicitudes,
                     HistorialEstadoRepository historial, CalculadoraCostoServicio calculadora) {
        this.clientes = clientes;
        this.tecnicos = tecnicos;
        this.solicitudes = solicitudes;
        this.historial = historial;
        this.calculadora = calculadora;
    }

    /** Carga los datos solo si la base está vacía. Devuelve true si cargó. */
    @Transactional
    public boolean cargarSiVacia() {
        if (clientes.count() > 0 || tecnicos.count() > 0 || solicitudes.count() > 0) {
            return false;
        }
        List<Cliente> listaClientes = new ArrayList<>();
        for (String[] c : CLIENTES) {
            listaClientes.add(clientes.save(new Cliente(c[0], c[1], c[2], TipoCliente.valueOf(c[3]))));
        }
        List<Tecnico> listaTecnicos = new ArrayList<>();
        for (Object[] t : TECNICOS) {
            listaTecnicos.add(tecnicos.save(new Tecnico((String) t[0], (Especialidad) t[1], (Boolean) t[2])));
        }

        Random azar = new Random(SEMILLA);
        List<EstadoNombre> destinos = distribucion();
        Collections.shuffle(destinos, azar);
        LocalDateTime fecha = INICIO;
        for (EstadoNombre destino : destinos) {
            fecha = fecha.plusHours(20 + azar.nextInt(10)).plusMinutes(azar.nextInt(60));
            Cliente cliente = listaClientes.get(azar.nextInt(listaClientes.size()));
            crearSolicitud(destino, cliente, listaTecnicos, azar, fecha);
        }
        return true;
    }

    /** 60 solicitudes: 10 registradas, 10 asignadas, 10 en atención, 8 en espera, 14 resueltas y 8 canceladas. */
    static List<EstadoNombre> distribucion() {
        List<EstadoNombre> lista = new ArrayList<>();
        agregar(lista, EstadoNombre.REGISTRADA, 10);
        agregar(lista, EstadoNombre.ASIGNADA, 10);
        agregar(lista, EstadoNombre.EN_ATENCION, 10);
        agregar(lista, EstadoNombre.EN_ESPERA, 8);
        agregar(lista, EstadoNombre.RESUELTA, 14);
        agregar(lista, EstadoNombre.CANCELADA, 8);
        return lista;
    }

    private static void agregar(List<EstadoNombre> lista, EstadoNombre estado, int veces) {
        for (int i = 0; i < veces; i++) {
            lista.add(estado);
        }
    }

    private void crearSolicitud(EstadoNombre destino, Cliente cliente, List<Tecnico> listaTecnicos,
                                Random azar, LocalDateTime fecha) {
        TipoServicio tipo = azar.nextBoolean() ? TipoServicio.SOFTWARE : TipoServicio.HARDWARE;
        int equipos = 1 + azar.nextInt(10);
        int dado = azar.nextInt(10);
        Prioridad prioridad = dado < 5 ? Prioridad.NORMAL : dado < 8 ? Prioridad.URGENTE : Prioridad.CRITICA;
        DesgloseCosto costo = calculadora.calcular(new SolicitudServicio(tipo, equipos, prioridad, cliente.getTipo()));

        Solicitud solicitud = solicitudes.save(new Solicitud("TMP-" + fecha, cliente, tipo, equipos, prioridad,
                costo.total(), fecha));
        solicitud.setCodigo(String.format("SOL-%05d", solicitud.getId()));
        historial.save(new HistorialEstado(solicitud, null, EstadoNombre.REGISTRADA,
                "Solicitud registrada. Costo calculado: S/ " + costo.total().toPlainString(), fecha));

        // Se recorre la máquina de estados real (Pregunta 02) y se guardan sus eventos.
        RelojAjustable reloj = new RelojAjustable(fecha, ZONA);
        List<EventoCambioEstado> eventos = new ArrayList<>();
        PublicadorEventos publicador = new PublicadorEventos();
        publicador.suscribir(eventos::add);
        SolicitudAtencion atencion = SolicitudAtencion.registrar(solicitud.getCodigo(), cliente.getCorreo(),
                costo, publicador, reloj);

        List<Tecnico> aptos = listaTecnicos.stream().filter(t -> t.puedeAtender(tipo)).toList();
        Tecnico tecnico = aptos.get(azar.nextInt(aptos.size()));
        boolean conEspera = azar.nextBoolean();

        if (destino == EstadoNombre.CANCELADA) {
            if (conEspera) {
                paso(reloj, azar);
                atencion.asignar(tecnico.getNombre());
            }
            paso(reloj, azar);
            atencion.cancelar(elegir(MOTIVOS_CANCELACION, azar));
        } else if (destino != EstadoNombre.REGISTRADA) {
            paso(reloj, azar);
            atencion.asignar(tecnico.getNombre());
            if (destino != EstadoNombre.ASIGNADA) {
                paso(reloj, azar);
                atencion.iniciarAtencion();
                if (destino == EstadoNombre.EN_ESPERA || (destino == EstadoNombre.RESUELTA && conEspera)) {
                    paso(reloj, azar);
                    atencion.ponerEnEspera(elegir(MOTIVOS_ESPERA, azar));
                }
                if (destino == EstadoNombre.RESUELTA) {
                    if (conEspera) {
                        paso(reloj, azar);
                        atencion.reanudar(elegir(OBSERVACIONES, azar));
                    }
                    paso(reloj, azar);
                    atencion.resolver(elegir(DIAGNOSTICOS, azar));
                }
            }
        }

        for (EventoCambioEstado evento : eventos) {
            historial.save(new HistorialEstado(solicitud, evento.estadoAnterior(), evento.estadoNuevo(),
                    evento.detalle(), evento.fecha()));
        }
        solicitud.setEstado(atencion.estado());
        if (atencion.tecnico() != null) {
            solicitud.setTecnico(tecnico);
        }
        solicitud.setDiagnostico(atencion.diagnostico());
        solicitud.setMotivoCancelacion(atencion.motivoCancelacion());
        solicitudes.save(solicitud);
    }

    private static void paso(RelojAjustable reloj, Random azar) {
        reloj.avanzar(Duration.ofMinutes(40 + azar.nextInt(240)));
    }

    private static String elegir(String[] opciones, Random azar) {
        return opciones[azar.nextInt(opciones.length)];
    }
}
