package com.empresa.soporte.pregunta03;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.dto.ClienteForm;
import com.empresa.soporte.pregunta03.dto.TecnicoForm;
import com.empresa.soporte.pregunta03.excepcion.DatosInvalidosException;
import com.empresa.soporte.pregunta03.excepcion.DocumentoDuplicadoException;
import com.empresa.soporte.pregunta03.excepcion.EliminacionRestringidaException;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

@DisplayName("Pregunta 03 - CRUD de clientes y técnicos")
class ClienteTecnicoTest extends BaseIntegracion {

    @Test
    @DisplayName("Duplicidad: no se registra otro cliente con el mismo documento")
    void documentoDuplicadoEnAlta() {
        cliente("Ana Ruiz", "45781236", TipoCliente.REGULAR);

        DocumentoDuplicadoException error = assertThrows(DocumentoDuplicadoException.class,
                () -> cliente("Otra Persona", "45781236", TipoCliente.CORPORATIVO));

        assertTrue(error.getMessage().contains("45781236"), error.getMessage());
        assertEquals(1, clienteRepo.count());
    }

    @Test
    @DisplayName("Duplicidad: al editar no se puede tomar el documento de otro cliente")
    void documentoDuplicadoEnEdicion() {
        cliente("Ana Ruiz", "45781236", TipoCliente.REGULAR);
        Cliente segundo = cliente("Luis Soto", "70125489", TipoCliente.REGULAR);

        ClienteForm form = ClienteForm.desde(segundo);
        form.setDocumento("45781236");

        assertThrows(DocumentoDuplicadoException.class, () -> clienteService.actualizar(segundo.getId(), form));
        assertEquals("70125489", clienteRepo.findById(segundo.getId()).orElseThrow().getDocumento());
    }

    @Test
    @DisplayName("Duplicidad: la restricción UNIQUE de la base también lo impide")
    void restriccionUnicaEnBase() {
        clienteRepo.saveAndFlush(new Cliente("A", "20512345671", "a@example.com", TipoCliente.CORPORATIVO));

        assertThrows(DataIntegrityViolationException.class, () -> clienteRepo.saveAndFlush(
                new Cliente("B", "20512345671", "b@example.com", TipoCliente.CORPORATIVO)));
    }

    @Test
    @DisplayName("Eliminación restringida: un cliente con solicitudes no se elimina")
    void clienteConSolicitudesNoSeElimina() {
        Cliente cliente = cliente("Ana Ruiz", "45781236", TipoCliente.REGULAR);
        registrar(cliente, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);

        assertThrows(EliminacionRestringidaException.class, () -> clienteService.eliminar(cliente.getId()));
        assertTrue(clienteRepo.existsById(cliente.getId()));
    }

    @Test
    @DisplayName("Un cliente sin solicitudes sí se elimina")
    void clienteSinSolicitudesSeElimina() {
        Cliente cliente = cliente("Ana Ruiz", "45781236", TipoCliente.REGULAR);

        clienteService.eliminar(cliente.getId());

        assertEquals(0, clienteRepo.count());
    }

    @Test
    @DisplayName("Eliminación restringida: un técnico con solicitudes no se elimina")
    void tecnicoConSolicitudesNoSeElimina() {
        Cliente cliente = cliente("Ana Ruiz", "45781236", TipoCliente.REGULAR);
        Tecnico tecnico = tecnico("Luis Pérez", Especialidad.SOFTWARE, true);
        Solicitud solicitud = registrar(cliente, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);
        cambiar(solicitud.getId(), EstadoNombre.ASIGNADA, tecnico.getId(), null);

        assertThrows(EliminacionRestringidaException.class, () -> tecnicoService.eliminar(tecnico.getId()));
        assertTrue(tecnicoRepo.existsById(tecnico.getId()));
    }

    @Test
    @DisplayName("No se cambia la especialidad si deja solicitudes abiertas incompatibles")
    void cambioDeEspecialidadIncompatible() {
        Cliente cliente = cliente("Ana Ruiz", "45781236", TipoCliente.REGULAR);
        Tecnico carla = tecnico("Carla Ramos", Especialidad.HARDWARE, true);
        Solicitud solicitud = registrar(cliente, TipoServicio.HARDWARE, 2, Prioridad.NORMAL);
        cambiar(solicitud.getId(), EstadoNombre.ASIGNADA, carla.getId(), null);

        TecnicoForm aSoftware = TecnicoForm.desde(carla);
        aSoftware.setEspecialidad(Especialidad.SOFTWARE);
        assertThrows(DatosInvalidosException.class, () -> tecnicoService.actualizar(carla.getId(), aSoftware));
        assertEquals(Especialidad.HARDWARE, tecnicoRepo.findById(carla.getId()).orElseThrow().getEspecialidad());

        TecnicoForm aAmbas = TecnicoForm.desde(carla);
        aAmbas.setEspecialidad(Especialidad.AMBAS);
        tecnicoService.actualizar(carla.getId(), aAmbas);
        assertEquals(Especialidad.AMBAS, tecnicoRepo.findById(carla.getId()).orElseThrow().getEspecialidad());
    }
}
