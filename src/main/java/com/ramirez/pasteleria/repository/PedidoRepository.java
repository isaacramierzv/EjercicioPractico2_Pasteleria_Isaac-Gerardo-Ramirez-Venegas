/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.repository;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.domain.EstadoPedido;
import com.ramirez.pasteleria.domain.Pedido;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Historial del cliente
    List<Pedido> findByUsuarioUsernameOrderByFechaDesc(String username);

    // Un cliente solo puede consultar sus propios pedidos
    Optional<Pedido> findByIdAndUsuarioUsername(Long id, String username);

    // Reporte de administración
    List<Pedido> findAllByOrderByFechaDesc();

    // Total vendido, sin contar los pedidos con el estado indicado (se usa EstadoPedido.Anulado)
    @Query("SELECT COALESCE(SUM(p.total), 0) FROM Pedido p WHERE p.estado <> :excluido")
    BigDecimal totalVendido(@Param("excluido") EstadoPedido excluido);
}