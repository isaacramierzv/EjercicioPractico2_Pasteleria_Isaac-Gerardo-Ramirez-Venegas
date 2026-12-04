package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.domain.CategoriaPostre;
import com.ramirez.pasteleria.repository.CategoriaPostreRepository;
import com.ramirez.pasteleria.service.CategoriaPostreService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaPostreServiceImpl implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaRepository;

    public CategoriaPostreServiceImpl(CategoriaPostreRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<CategoriaPostre> listar() {
        return categoriaRepository.findAll();
    }

    @Override
    public CategoriaPostre buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
    }

    @Override
    public CategoriaPostre guardar(CategoriaPostre categoria) {
        return categoriaRepository.saveAndFlush(categoria);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        categoriaRepository.deleteById(id);
        categoriaRepository.flush(); // fuerza el error de llave foránea aquí (categoría con postres)
    }
}
