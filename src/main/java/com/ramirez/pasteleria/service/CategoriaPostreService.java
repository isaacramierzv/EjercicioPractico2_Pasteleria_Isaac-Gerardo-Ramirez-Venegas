package com.ramirez.pasteleria.service;

import com.ramirez.pasteleria.domain.CategoriaPostre;
import java.util.List;

public interface CategoriaPostreService {

    List<CategoriaPostre> listar();

    CategoriaPostre buscar(Long id);

    CategoriaPostre guardar(CategoriaPostre categoria);

    void eliminar(Long id);
}
