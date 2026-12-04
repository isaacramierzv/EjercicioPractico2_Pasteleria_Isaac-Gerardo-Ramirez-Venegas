package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.domain.Postre;
import com.ramirez.pasteleria.dto.ItemCarritoDTO;
import com.ramirez.pasteleria.dto.ResumenCarritoDTO;
import com.ramirez.pasteleria.repository.PostreRepository;
import com.ramirez.pasteleria.service.CarritoService;
import com.ramirez.pasteleria.service.ParametroService;
import com.ramirez.pasteleria.session.CarritoSesion;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CarritoServiceImpl implements CarritoService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final CarritoSesion carritoSesion;
    private final PostreRepository postreRepository;
    private final ParametroService parametroService;

    public CarritoServiceImpl(CarritoSesion carritoSesion,
                              PostreRepository postreRepository,
                              ParametroService parametroService) {
        this.carritoSesion = carritoSesion;
        this.postreRepository = postreRepository;
        this.parametroService = parametroService;
    }

    @Override
    public void agregar(Long postreId, int cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1");
        }
        Postre postre = obtenerPostreDisponible(postreId);
        int nuevaCantidad = carritoSesion.getCantidades().getOrDefault(postreId, 0) + cantidad;
        validarExistencias(postre, nuevaCantidad);
        carritoSesion.getCantidades().put(postreId, nuevaCantidad);
    }

    @Override
    public void cambiarCantidad(Long postreId, int cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1");
        }
        if (!carritoSesion.getCantidades().containsKey(postreId)) {
            throw new IllegalArgumentException("El postre no está en el carrito");
        }
        Postre postre = obtenerPostreDisponible(postreId);
        validarExistencias(postre, cantidad);
        carritoSesion.getCantidades().put(postreId, cantidad);
    }

    @Override
    public void quitar(Long postreId) {
        carritoSesion.getCantidades().remove(postreId);
    }

    @Override
    public void vaciar() {
        carritoSesion.getCantidades().clear();
    }

    @Override
    public ResumenCarritoDTO resumen() {
        List<ItemCarritoDTO> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        Iterator<Map.Entry<Long, Integer>> iterador = carritoSesion.getCantidades().entrySet().iterator();
        while (iterador.hasNext()) {
            Map.Entry<Long, Integer> entrada = iterador.next();
            Postre postre = postreRepository.findById(entrada.getKey()).orElse(null);
            if (postre == null || !postre.isActivo()) {
                iterador.remove(); // el postre ya no está disponible
                continue;
            }
            ItemCarritoDTO item = new ItemCarritoDTO(postre, entrada.getValue());
            items.add(item);
            subtotal = subtotal.add(item.getSubtotal());
        }

        // Impuesto y envío se leen de la tabla parametro
        BigDecimal ivaPorcentaje = parametroService.getIvaPorcentaje();
        BigDecimal impuesto = subtotal.multiply(ivaPorcentaje).divide(CIEN, 2, RoundingMode.HALF_UP);
        BigDecimal envio = items.isEmpty() ? BigDecimal.ZERO : parametroService.getCostoEnvio();
        BigDecimal total = subtotal.add(impuesto).add(envio);

        return new ResumenCarritoDTO(items, subtotal, ivaPorcentaje, impuesto, envio, total);
    }

    private Postre obtenerPostreDisponible(Long postreId) {
        Postre postre = postreRepository.findById(postreId)
                .orElseThrow(() -> new IllegalArgumentException("El postre no existe"));
        if (!postre.isActivo()) {
            throw new IllegalStateException("El postre " + postre.getNombre() + " no está disponible");
        }
        return postre;
    }

    private void validarExistencias(Postre postre, int cantidadSolicitada) {
        if (cantidadSolicitada > postre.getExistencias()) {
            throw new IllegalStateException("Solo hay " + postre.getExistencias()
                    + " unidades disponibles de " + postre.getNombre());
        }
    }
}
