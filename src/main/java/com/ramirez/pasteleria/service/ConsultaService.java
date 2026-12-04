package com.ramirez.pasteleria.service;

import com.ramirez.pasteleria.domain.Postre;
import com.ramirez.pasteleria.dto.VentaPostreDTO;
import java.math.BigDecimal;
import java.util.List;

public interface ConsultaService {

    // Consulta 1 (derivada)
    List<Postre> postresActivosPorCategoria(Long categoriaId);

    // Consulta 2 (JPQL)
    List<Postre> postresDisponiblesPorPrecio(BigDecimal precioMin, BigDecimal precioMax);

    // Consulta 3 (SQL nativa)
    List<VentaPostreDTO> reporteVentas();
}
