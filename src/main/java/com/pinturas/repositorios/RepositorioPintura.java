package com.pinturas.repositorios;

import com.pinturas.modelos.Pintura;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepositorioPintura extends CrudRepository<Pintura, Long> {
    List<Pintura> findAllByOrderByTituloAsc();

    Optional<Pintura> findFirstByTituloIgnoreCase(String titulo);

    @Modifying
    @Query("update Pintura p set p.cantidad = p.cantidad - 1 where p.id = :id and p.cantidad > 0")
    int descontarCopia(@Param("id") Long id);
}
