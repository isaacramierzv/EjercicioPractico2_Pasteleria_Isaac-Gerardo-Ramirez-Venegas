package com.ramirez.pasteleria.service;

import com.ramirez.pasteleria.domain.Parametro;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public interface ParametroService {

    // Solo los NOMBRES de las claves; los valores viven en la tabla parametro
    String IVA_PORCENTAJE = "IVA_PORCENTAJE";
    String COSTO_ENVIO = "COSTO_ENVIO";

    List<Parametro> listar();

    Parametro buscar(Long id);

    boolean claveExiste(String clave);

    Set<String> clavesProtegidas();

    Parametro guardar(Parametro parametro);

    void eliminar(Long id);

    BigDecimal obtenerValor(String clave);

    BigDecimal getIvaPorcentaje();

    BigDecimal getCostoEnvio();
}
