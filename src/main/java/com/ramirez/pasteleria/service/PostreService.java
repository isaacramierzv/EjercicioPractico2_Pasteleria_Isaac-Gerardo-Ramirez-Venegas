package com.ramirez.pasteleria.service;

import com.ramirez.pasteleria.domain.Postre;
import java.util.List;

public interface PostreService {

    List<Postre> listar();

    List<Postre> listarCatalogo();

    Postre buscar(Long id);

    Postre guardar(Postre postre);

    void eliminar(Long id);
}
