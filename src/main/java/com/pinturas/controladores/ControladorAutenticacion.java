package com.pinturas.controladores;

import com.pinturas.formularios.FormularioRegistro;
import com.pinturas.servicios.Limitador;
import com.pinturas.servicios.ServicioUsuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
public class ControladorAutenticacion {

    private final ServicioUsuario servicioUsuario;
    private final Limitador limitador;

    public ControladorAutenticacion(ServicioUsuario servicioUsuario, Limitador limitador) {
        this.servicioUsuario = servicioUsuario;
        this.limitador = limitador;
    }

    @GetMapping("/")
    public String raiz(Principal principal) {
        return principal == null ? "redirect:/login" : "redirect:/pinturas";
    }

    @GetMapping("/login")
    public String formularioLogin(Principal principal) {
        return principal == null ? "login" : "redirect:/pinturas";
    }

    @GetMapping("/seguridad")
    public String seguridad() {
        return "seguridad";
    }

    @GetMapping("/registro")
    public String formularioRegistro(@ModelAttribute("registro") FormularioRegistro registro, Principal principal) {
        return principal == null ? "registro" : "redirect:/pinturas";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registro") FormularioRegistro registro,
                            BindingResult resultado, HttpServletRequest peticion) throws ServletException {
        if (peticion.getUserPrincipal() != null) {
            return "redirect:/pinturas";
        }
        if (limitador.agotado("registro", peticion.getRemoteAddr())) {
            resultado.reject("espera", "Se crearon muchas cuentas desde tu conexión. Espera unos minutos.");
            return "registro";
        }
        if (!servicioUsuario.registrar(registro, resultado)) {
            return "registro";
        }
        limitador.anotar("registro", peticion.getRemoteAddr());
        peticion.getSession(true);
        peticion.changeSessionId();
        peticion.login(registro.getCorreo().trim().toLowerCase(), registro.getPassword());
        return "redirect:/pinturas";
    }
}
