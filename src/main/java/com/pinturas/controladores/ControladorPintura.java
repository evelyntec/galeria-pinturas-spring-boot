package com.pinturas.controladores;

import com.pinturas.formularios.FormularioPintura;
import com.pinturas.modelos.Pintura;
import com.pinturas.modelos.Usuario;
import com.pinturas.servicios.Limitador;
import com.pinturas.servicios.ServicioCompra;
import com.pinturas.servicios.ServicioPintura;
import com.pinturas.servicios.ServicioUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class ControladorPintura {

    private static final String NO_EXISTE = "Esa obra ya no está en la galería.";
    private static final String AJENA = "Solo quien publicó la obra puede cambiarla.";

    private final ServicioPintura servicioPintura;
    private final ServicioUsuario servicioUsuario;
    private final ServicioCompra servicioCompra;
    private final Limitador limitador;

    public ControladorPintura(ServicioPintura servicioPintura, ServicioUsuario servicioUsuario,
                              ServicioCompra servicioCompra, Limitador limitador) {
        this.servicioPintura = servicioPintura;
        this.servicioUsuario = servicioUsuario;
        this.servicioCompra = servicioCompra;
        this.limitador = limitador;
    }

    @ModelAttribute("usuario")
    public Usuario usuario(Principal principal) {
        return servicioUsuario.buscarPorCorreo(principal.getName());
    }

    @GetMapping("/pinturas")
    public String index(Model modelo) {
        modelo.addAttribute("pinturas", servicioPintura.obtenerTodas());
        return "index";
    }

    @GetMapping("/pinturas/{numero}")
    public String detalle(@PathVariable Long numero, Model modelo, RedirectAttributes avisos) {
        Pintura pintura = servicioPintura.buscarPorId(numero);
        if (pintura == null) {
            return alCatalogo(avisos, NO_EXISTE);
        }
        modelo.addAttribute("pintura", pintura);
        modelo.addAttribute("compradores", servicioCompra.compradoresDe(pintura));
        return "detalle";
    }

    @GetMapping("/pinturas/nueva")
    public String formularioNueva(@ModelAttribute("formulario") FormularioPintura formulario) {
        return "agregar";
    }

    @PostMapping("/pinturas/nueva")
    public String crear(@ModelAttribute(name = "usuario", binding = false) Usuario usuario,
                        @Valid @ModelAttribute("formulario") FormularioPintura formulario,
                        BindingResult resultado, HttpServletRequest peticion, RedirectAttributes avisos) {
        if (limitador.agotado("publicar", peticion.getRemoteAddr())) {
            resultado.reject("espera", "Se publicaron muchas obras desde tu conexión. Espera unos minutos.");
        }
        if (!servicioPintura.guardar(new Pintura(usuario), formulario, resultado)) {
            return "agregar";
        }
        limitador.anotar("publicar", peticion.getRemoteAddr());
        avisos.addFlashAttribute("aviso", "Tu obra ya cuelga en la sala.");
        return "redirect:/pinturas";
    }

    @GetMapping("/pinturas/{numero}/editar")
    public String formularioEditar(@PathVariable Long numero, @ModelAttribute(name = "usuario", binding = false) Usuario usuario,
                                   Model modelo, RedirectAttributes avisos) {
        Pintura pintura = servicioPintura.buscarPorId(numero);
        if (pintura == null) {
            return alCatalogo(avisos, NO_EXISTE);
        }
        if (!pintura.esDe(usuario)) {
            return alCatalogo(avisos, AJENA);
        }
        modelo.addAttribute("pintura", pintura);
        modelo.addAttribute("formulario", FormularioPintura.desde(pintura));
        return "editar";
    }

    @PostMapping("/pinturas/{numero}/editar")
    public String actualizar(@PathVariable Long numero, @ModelAttribute(name = "usuario", binding = false) Usuario usuario,
                             @Valid @ModelAttribute("formulario") FormularioPintura formulario,
                             BindingResult resultado, Model modelo, RedirectAttributes avisos) {
        Pintura pintura = servicioPintura.buscarPorId(numero);
        if (pintura == null) {
            return alCatalogo(avisos, NO_EXISTE);
        }
        if (!pintura.esDe(usuario)) {
            return alCatalogo(avisos, AJENA);
        }
        if (!servicioPintura.guardar(pintura, formulario, resultado)) {
            modelo.addAttribute("pintura", pintura);
            return "editar";
        }
        avisos.addFlashAttribute("aviso", "Ficha actualizada.");
        return "redirect:/pinturas/" + numero;
    }

    @PostMapping("/pinturas/{numero}/eliminar")
    public String eliminar(@PathVariable Long numero, @ModelAttribute(name = "usuario", binding = false) Usuario usuario,
                           RedirectAttributes avisos) {
        Pintura pintura = servicioPintura.buscarPorId(numero);
        if (pintura == null) {
            return alCatalogo(avisos, NO_EXISTE);
        }
        if (!pintura.esDe(usuario)) {
            return alCatalogo(avisos, AJENA);
        }
        if (servicioCompra.tieneCompras(pintura)) {
            return alCatalogo(avisos, "Esa obra ya tiene copias vendidas, así que se queda en la galería.");
        }
        servicioPintura.eliminar(numero);
        return alCatalogo(avisos, "La obra se retiró de la sala.");
    }

    @PostMapping("/pinturas/{numero}/comprar")
    public String comprar(@PathVariable Long numero, @ModelAttribute(name = "usuario", binding = false) Usuario usuario,
                          RedirectAttributes avisos) {
        Pintura pintura = servicioPintura.buscarPorId(numero);
        if (pintura == null) {
            return alCatalogo(avisos, NO_EXISTE);
        }
        if (!servicioCompra.comprar(usuario, pintura)) {
            avisos.addFlashAttribute("aviso", "Se agotaron las copias de esta obra.");
            return "redirect:/pinturas/" + numero;
        }
        avisos.addFlashAttribute("aviso", "La copia ya está en tu colección.");
        return "redirect:/compras";
    }

    @GetMapping("/compras")
    public String compras(@ModelAttribute(name = "usuario", binding = false) Usuario usuario, Model modelo) {
        modelo.addAttribute("pinturas", servicioCompra.comprasDe(usuario));
        return "compras";
    }

    private String alCatalogo(RedirectAttributes avisos, String mensaje) {
        avisos.addFlashAttribute("aviso", mensaje);
        return "redirect:/pinturas";
    }
}
