package com.empresa.soporte.pregunta03.dto;

import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Formulario de cliente: solo los campos que el usuario puede escribir (el ID lo asigna la base). */
public class ClienteForm {

    @NotBlank(message = "Ingrese el nombre o la razón social.")
    @Size(max = 120, message = "Máximo 120 caracteres.")
    private String nombre;

    @NotBlank(message = "Ingrese el documento.")
    @Pattern(regexp = "\\d{8}|\\d{11}", message = "Use un DNI de 8 dígitos o un RUC de 11 dígitos.")
    private String documento;

    @NotBlank(message = "Ingrese el correo.")
    @Email(message = "Ingrese un correo válido.")
    @Size(max = 120, message = "Máximo 120 caracteres.")
    private String correo;

    @NotNull(message = "Seleccione el tipo de cliente.")
    private TipoCliente tipo;

    public static ClienteForm desde(Cliente cliente) {
        ClienteForm form = new ClienteForm();
        form.setNombre(cliente.getNombre());
        form.setDocumento(cliente.getDocumento());
        form.setCorreo(cliente.getCorreo());
        form.setTipo(cliente.getTipo());
        return form;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente tipo) {
        this.tipo = tipo;
    }
}
