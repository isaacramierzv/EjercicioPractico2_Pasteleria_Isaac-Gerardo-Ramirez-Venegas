package com.ramirez.pasteleria.service;

import com.ramirez.pasteleria.dto.ResumenCarritoDTO;

public interface CarritoService {

    void agregar(Long postreId, int cantidad);

    void cambiarCantidad(Long postreId, int cantidad);

    void quitar(Long postreId);

    void vaciar();

    ResumenCarritoDTO resumen();
}
