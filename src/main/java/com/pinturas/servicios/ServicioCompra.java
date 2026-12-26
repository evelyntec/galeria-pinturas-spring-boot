package com.pinturas.servicios;

import com.pinturas.modelos.Compra;
import com.pinturas.modelos.Pintura;
import com.pinturas.modelos.Usuario;
import com.pinturas.repositorios.RepositorioCompra;
import com.pinturas.repositorios.RepositorioPintura;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicioCompra {

    private final RepositorioCompra repositorioCompra;
    private final RepositorioPintura repositorioPintura;

    public ServicioCompra(RepositorioCompra repositorioCompra, RepositorioPintura repositorioPintura) {
        this.repositorioCompra = repositorioCompra;
        this.repositorioPintura = repositorioPintura;
    }

    @Transactional
    public boolean comprar(Usuario usuario, Pintura pintura) {
        if (repositorioPintura.descontarCopia(pintura.getId()) == 0) {
            return false;
        }
        repositorioCompra.save(new Compra(usuario, pintura));
        return true;
    }

    public boolean tieneCompras(Pintura pintura) {
        return repositorioCompra.existsByPintura(pintura);
    }

    public List<Pintura> comprasDe(Usuario usuario) {
        return repositorioCompra.findByUsuario(usuario).stream().map(Compra::getPintura).toList();
    }

    public List<Usuario> compradoresDe(Pintura pintura) {
        return repositorioCompra.findByPintura(pintura).stream().map(Compra::getUsuario).distinct().toList();
    }
}
