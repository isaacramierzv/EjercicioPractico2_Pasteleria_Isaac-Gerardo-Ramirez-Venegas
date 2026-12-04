package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.domain.Postre;
import com.ramirez.pasteleria.repository.PostreRepository;
import com.ramirez.pasteleria.service.PostreService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;

    public PostreServiceImpl(PostreRepository postreRepository) {
        this.postreRepository = postreRepository;
    }

    @Override
    public List<Postre> listar() {
        return postreRepository.findAll();
    }

    @Override
    public List<Postre> listarCatalogo() {
        return postreRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    public Postre buscar(Long id) {
        return postreRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Postre no encontrado"));
    }

    @Override
    public Postre guardar(Postre postre) {
        return postreRepository.saveAndFlush(postre);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        postreRepository.deleteById(id);
        postreRepository.flush(); // fuerza el error de llave foránea aquí (postre con pedidos)
    }
}
