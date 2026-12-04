package com.ramirez.pasteleria.repository;

import com.ramirez.pasteleria.domain.DetallePedido;
import com.ramirez.pasteleria.dto.VentaPostreDTO;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    // Consulta 3: SQL nativa con JOIN y GROUP BY (los pedidos anulados no cuentan)
    @Query(value = "SELECT p.nombre AS nombre, "
            + "SUM(d.cantidad) AS unidades, "
            + "SUM(d.precio_historico * d.cantidad) AS total "
            + "FROM detalle_pedido d "
            + "JOIN postre p ON p.id_postre = d.id_postre "
            + "JOIN pedido ped ON ped.id_pedido = d.id_pedido "
            + "WHERE ped.estado <> 'Anulado' "
            + "GROUP BY p.id_postre, p.nombre "
            + "ORDER BY total DESC", nativeQuery = true)
    List<VentaPostreDTO> reporteVentasPorPostre();
}
