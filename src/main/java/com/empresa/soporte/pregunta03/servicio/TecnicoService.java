package com.empresa.soporte.pregunta03.servicio;

import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.dto.TecnicoForm;
import com.empresa.soporte.pregunta03.excepcion.DatosInvalidosException;
import com.empresa.soporte.pregunta03.excepcion.EliminacionRestringidaException;
import com.empresa.soporte.pregunta03.excepcion.RecursoNoEncontradoException;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import com.empresa.soporte.pregunta03.repositorio.TecnicoRepository;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TecnicoService {

    private static final List<EstadoNombre> ABIERTAS =
            List.of(EstadoNombre.ASIGNADA, EstadoNombre.EN_ATENCION, EstadoNombre.EN_ESPERA);

    private final TecnicoRepository tecnicos;
    private final SolicitudRepository solicitudes;

    public TecnicoService(TecnicoRepository tecnicos, SolicitudRepository solicitudes) {
        this.tecnicos = tecnicos;
        this.solicitudes = solicitudes;
    }

    public List<Tecnico> listar() {
        return tecnicos.findAllByOrderByNombreAsc();
    }

    public Tecnico buscar(Long id) {
        return tecnicos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el técnico con ID " + id + "."));
    }

    /** Técnicos que pueden recibir una solicitud de este tipo: activos y con especialidad compatible. */
    public List<Tecnico> asignablesPara(TipoServicio tipo) {
        return tecnicos.findByActivoTrueAndEspecialidadInOrderByNombreAsc(Especialidad.compatiblesCon(tipo));
    }

    public Map<Long, Long> solicitudesPorTecnico() {
        Map<Long, Long> mapa = new LinkedHashMap<>();
        for (Tecnico tecnico : listar()) {
            mapa.put(tecnico.getId(), solicitudes.countByTecnicoId(tecnico.getId()));
        }
        return mapa;
    }

    @Transactional
    public Tecnico crear(TecnicoForm form) {
        return tecnicos.save(new Tecnico(form.getNombre().trim(), form.getEspecialidad(), form.isActivo()));
    }

    @Transactional
    public Tecnico actualizar(Long id, TecnicoForm form) {
        Tecnico tecnico = buscar(id);
        verificarEspecialidad(tecnico, form.getEspecialidad());
        tecnico.setNombre(form.getNombre().trim());
        tecnico.setEspecialidad(form.getEspecialidad());
        tecnico.setActivo(form.isActivo());
        return tecnicos.save(tecnico);
    }

    /**
     * No permite cambiar la especialidad si el técnico quedaría a cargo de solicitudes abiertas
     * (asignadas, en atención o en espera) de un tipo de servicio que ya no atiende.
     */
    private void verificarEspecialidad(Tecnico tecnico, Especialidad nueva) {
        if (nueva == null || nueva == tecnico.getEspecialidad()) {
            return;
        }
        List<TipoServicio> noAtendidos = Arrays.stream(TipoServicio.values()).filter(t -> !nueva.atiende(t)).toList();
        if (noAtendidos.isEmpty()) {
            return;
        }
        long afectadas = solicitudes.countByTecnicoIdAndEstadoInAndTipoServicioIn(tecnico.getId(), ABIERTAS, noAtendidos);
        if (afectadas > 0) {
            throw new DatosInvalidosException("No se puede cambiar la especialidad de " + tecnico.getNombre() + " a "
                    + nueva.getEtiqueta() + ": tiene " + afectadas + " solicitud(es) abierta(s) de un tipo que dejaría"
                    + " de atender. Resuélvalas, cancélelas o reasígnelas primero.");
        }
    }

    @Transactional
    public void eliminar(Long id) {
        Tecnico tecnico = buscar(id);
        long vinculadas = solicitudes.countByTecnicoId(id);
        if (vinculadas > 0) {
            throw new EliminacionRestringidaException("No se puede eliminar a " + tecnico.getNombre() + ": tiene "
                    + vinculadas + " solicitud(es) vinculada(s). Puede marcarlo como inactivo.");
        }
        tecnicos.delete(tecnico);
    }
}
