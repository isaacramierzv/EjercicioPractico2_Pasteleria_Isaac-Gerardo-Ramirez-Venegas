package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.domain.Postre;
import com.ramirez.pasteleria.dto.VentaPostreDTO;
import com.ramirez.pasteleria.repository.DetallePedidoRepository;
import com.ramirez.pasteleria.repository.PostreRepository;
import com.ramirez.pasteleria.service.ConsultaService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ConsultaServiceImpl implements ConsultaService {

    private final PostreRepository postreRepository;
    private final DetallePedidoRepository detalleRepository;

    public ConsultaServiceImpl(PostreRepository postreRepository, DetallePedidoRepository detalleRepository) {
        this.postreRepository = postreRepository;
        this.detalleRepository = detalleRepository;
    }

    @Override
    public List<Postre> postresActivosPorCategoria(Long categoriaId) {
        return postreRepository.findByCategoriaIdAndActivoTrueOrderByNombreAsc(categoriaId);
    }

    @Override
    public List<Postre> postresDisponiblesPorPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        return postreRepository.buscarPorRangoPrecio(precioMin, precioMax);
    }

    @Override
    public List<VentaPostreDTO> reporteVentas() {
        return detalleRepository.reporteVentasPorPostre();
    }
}
