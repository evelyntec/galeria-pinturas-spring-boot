package com.pinturas.formularios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class FormularioRegistro {

    @NotBlank(message = "Escribe tu nombre")
    @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
    private String nombre;

    @NotBlank(message = "Escribe tu apellido")
    @Size(min = 3, max = 60, message = "El apellido debe tener entre 3 y 60 caracteres")
    private String apellido;

    @NotBlank(message = "Escribe un correo válido")
    @Email(message = "Escribe un correo válido")
    @Size(max = 120, message = "El correo es demasiado largo")
    private String correo;

    @NotBlank(message = "Escribe una contraseña")
    @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres")
    private String password;

    private String confirmarPassword;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmarPassword() { return confirmarPassword; }
    public void setConfirmarPassword(String confirmarPassword) { this.confirmarPassword = confirmarPassword; }
}
