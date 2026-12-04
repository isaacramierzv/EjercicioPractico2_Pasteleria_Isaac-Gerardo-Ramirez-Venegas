package com.ramirez.pasteleria.dto;

import java.math.BigDecimal;
import java.util.List;

public class ResumenCarritoDTO {

    private final List<ItemCarritoDTO> items;
    private final BigDecimal subtotal;
    private final BigDecimal ivaPorcentaje;
    private final BigDecimal impuesto;
    private final BigDecimal envio;
    private final BigDecimal total;

    public ResumenCarritoDTO(List<ItemCarritoDTO> items, BigDecimal subtotal, BigDecimal ivaPorcentaje,
                             BigDecimal impuesto, BigDecimal envio, BigDecimal total) {
        this.items = items;
        this.subtotal = subtotal;
        this.ivaPorcentaje = ivaPorcentaje;
        this.impuesto = impuesto;
        this.envio = envio;
        this.total = total;
    }

    public List<ItemCarritoDTO> getItems() { return items; }

    public BigDecimal getSubtotal() { return subtotal; }

    public BigDecimal getIvaPorcentaje() { return ivaPorcentaje; }

    public BigDecimal getImpuesto() { return impuesto; }

    public BigDecimal getEnvio() { return envio; }

    public BigDecimal getTotal() { return total; }

    public boolean isVacio() { return items.isEmpty(); }
}
