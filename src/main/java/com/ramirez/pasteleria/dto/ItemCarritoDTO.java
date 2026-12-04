package com.ramirez.pasteleria.dto;

import com.ramirez.pasteleria.domain.Postre;
import java.math.BigDecimal;

public class ItemCarritoDTO {

    private final Postre postre;
    private final int cantidad;
    private final BigDecimal subtotal;

    public ItemCarritoDTO(Postre postre, int cantidad) {
        this.postre = postre;
        this.cantidad = cantidad;
        this.subtotal = postre.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    public Postre getPostre() { return postre; }

    public int getCantidad() { return cantidad; }

    public BigDecimal getSubtotal() { return subtotal; }
}
