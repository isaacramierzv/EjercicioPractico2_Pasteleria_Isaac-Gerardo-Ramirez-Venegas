package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.domain.Parametro;
import com.ramirez.pasteleria.repository.ParametroRepository;
import com.ramirez.pasteleria.service.ParametroService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ParametroServiceImpl implements ParametroService {

    private static final Set<String> CLAVES_PROTEGIDAS = Set.of(IVA_PORCENTAJE, COSTO_ENVIO);

    private final ParametroRepository parametroRepository;

    public ParametroServiceImpl(ParametroRepository parametroRepository) {
        this.parametroRepository = parametroRepository;
    }

    @Override
    public List<Parametro> listar() {
        return parametroRepository.findAll();
    }

    @Override
    public Parametro buscar(Long id) {
        return parametroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Parámetro no encontrado"));
    }

    @Override
    public boolean claveExiste(String clave) {
        return parametroRepository.existsByClave(clave);
    }

    @Override
    public Set<String> clavesProtegidas() {
        return CLAVES_PROTEGIDAS;
    }

    @Override
    public Parametro guardar(Parametro parametro) {
        return parametroRepository.save(parametro);
    }

    @Override
    public void eliminar(Long id) {
        Parametro parametro = buscar(id);
        if (CLAVES_PROTEGIDAS.contains(parametro.getClave())) {
            throw new IllegalStateException("Este parámetro es necesario para el carrito y no se puede eliminar");
        }
        parametroRepository.deleteById(id);
    }

    @Override
    public BigDecimal obtenerValor(String clave) {
        return parametroRepository.findByClave(clave)
                .map(Parametro::getValor)
                .orElseThrow(() -> new IllegalStateException(
                        "Falta el parámetro " + clave + " en la tabla parametro"));
    }

    @Override
    public BigDecimal getIvaPorcentaje() {
        return obtenerValor(IVA_PORCENTAJE);
    }

    @Override
    public BigDecimal getCostoEnvio() {
        return obtenerValor(COSTO_ENVIO);
    }
}
