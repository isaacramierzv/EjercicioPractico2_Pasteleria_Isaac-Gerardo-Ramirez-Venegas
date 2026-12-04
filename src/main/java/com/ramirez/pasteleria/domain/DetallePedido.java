/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.domain;

/**
 *
 * @author izaac
 */
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_pedido")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pedido")
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_postre")
    private Postre postre;

    // Precio del postre al momento de la compra
    @Column(name = "precio_historico", nullable = false)
    private BigDecimal precioHistorico;

    @Column(nullable = false)
    private Integer cantidad;

    // No existe en la tabla: se calcula
    public BigDecimal getSubtotal() {
        if (precioHistorico == null || cantidad == null) {
            return BigDecimal.ZERO;
        }
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }

    public Postre getPostre() { return postre; }
    public void setPostre(Postre postre) { this.postre = postre; }

    public BigDecimal getPrecioHistorico() { return precioHistorico; }
    public void setPrecioHistorico(BigDecimal precioHistorico) { this.precioHistorico = precioHistorico; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}