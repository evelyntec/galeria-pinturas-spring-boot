package com.pinturas.servicios;

import com.pinturas.formularios.FormularioPintura;
import com.pinturas.modelos.Pintura;
import com.pinturas.repositorios.RepositorioPintura;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.util.List;

@Service
public class ServicioPintura {

    private final RepositorioPintura repositorioPintura;

    public ServicioPintura(RepositorioPintura repositorioPintura) {
        this.repositorioPintura = repositorioPintura;
    }

    public List<Pintura> obtenerTodas() {
        return repositorioPintura.findAllByOrderByTituloAsc();
    }

    public Pintura buscarPorId(Long id) {
        return repositorioPintura.findById(id).orElse(null);
    }

    public boolean guardar(Pintura pintura, FormularioPintura formulario, BindingResult resultado) {
        if (formulario.getTitulo() != null && tituloDuplicado(formulario.getTitulo().trim(), pintura.getId())) {
            resultado.rejectValue("titulo", "Coincide", "Ya hay una obra con ese título");
        }
        if (resultado.hasErrors()) {
            return false;
        }
        formulario.copiarEn(pintura);
        repositorioPintura.save(pintura);
        return true;
    }

    public void eliminar(Long id) {
        repositorioPintura.deleteById(id);
    }

    private boolean tituloDuplicado(String titulo, Long idActual) {
        return repositorioPintura.findFirstByTituloIgnoreCase(titulo)
                .filter(existente -> !existente.getId().equals(idActual))
                .isPresent();
    }
}
