package com.pinturas.servicios;

import com.pinturas.formularios.FormularioRegistro;
import com.pinturas.modelos.Usuario;
import com.pinturas.repositorios.RepositorioUsuario;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.nio.charset.StandardCharsets;

@Service
public class ServicioUsuario {

    private static final int LIMITE_BCRYPT = 72;

    private final RepositorioUsuario repositorioUsuario;
    private final BCryptPasswordEncoder codificador;

    public ServicioUsuario(RepositorioUsuario repositorioUsuario, BCryptPasswordEncoder codificador) {
        this.repositorioUsuario = repositorioUsuario;
        this.codificador = codificador;
    }

    public boolean registrar(FormularioRegistro registro, BindingResult resultado) {
        String password = registro.getPassword();
        if (password != null && !password.equals(registro.getConfirmarPassword())) {
            resultado.rejectValue("confirmarPassword", "Coincide", "Las contraseñas no coinciden");
        }
        if (password != null && password.getBytes(StandardCharsets.UTF_8).length > LIMITE_BCRYPT) {
            resultado.rejectValue("password", "Largo", "Usa una contraseña más corta");
        }
        if (resultado.hasErrors()) {
            return false;
        }
        String correo = registro.getCorreo().trim().toLowerCase();
        if (repositorioUsuario.findByCorreo(correo).isPresent()) {
            resultado.rejectValue("correo", "Coincide", "Ya existe una cuenta con ese correo");
            return false;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(registro.getNombre().trim());
        usuario.setApellido(registro.getApellido().trim());
        usuario.setCorreo(correo);
        usuario.setPassword(codificador.encode(password));
        repositorioUsuario.save(usuario);
        return true;
    }

    public Usuario buscarPorCorreo(String correo) {
        return repositorioUsuario.findByCorreo(correo).orElseThrow();
    }
}
