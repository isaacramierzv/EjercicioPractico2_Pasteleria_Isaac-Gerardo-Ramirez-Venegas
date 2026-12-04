package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.domain.DetallePedido;
import com.ramirez.pasteleria.domain.EstadoPedido;
import com.ramirez.pasteleria.domain.Pedido;
import com.ramirez.pasteleria.domain.Postre;
import com.ramirez.pasteleria.domain.Usuario;
import com.ramirez.pasteleria.dto.ItemCarritoDTO;
import com.ramirez.pasteleria.dto.ResumenCarritoDTO;
import com.ramirez.pasteleria.repository.PedidoRepository;
import com.ramirez.pasteleria.repository.UsuarioRepository;
import com.ramirez.pasteleria.service.CarritoService;
import com.ramirez.pasteleria.service.PedidoService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CarritoService carritoService;

    public PedidoServiceImpl(PedidoRepository pedidoRepository,
                             UsuarioRepository usuarioRepository,
                             CarritoService carritoService) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.carritoService = carritoService;
    }

    // Todo ocurre en una sola transacción: si algo falla, no se guarda el pedido ni se descuentan existencias
    @Override
    @Transactional
    public Pedido confirmar(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

        ResumenCarritoDTO resumen = carritoService.resumen();
        if (resumen.isVacio()) {
            throw new IllegalStateException("El carrito está vacío");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setSubtotal(resumen.getSubtotal());
        pedido.setImpuesto(resumen.getImpuesto());
        pedido.setEnvio(resumen.getEnvio());
        pedido.setTotal(resumen.getTotal());
        pedido.setEstado(EstadoPedido.Activo);

        for (ItemCarritoDTO item : resumen.getItems()) {
            Postre postre = item.getPostre();
            if (item.getCantidad() > postre.getExistencias()) {
                throw new IllegalStateException("Solo hay " + postre.getExistencias()
                        + " unidades disponibles de " + postre.getNombre());
            }
            postre.setExistencias(postre.getExistencias() - item.getCantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setPostre(postre);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioHistorico(postre.getPrecio()); // precio al momento de la compra
            pedido.agregarDetalle(detalle);
        }

        Pedido guardado = pedidoRepository.save(pedido);
        carritoService.vaciar();
        return guardado;
    }

    @Override
    public List<Pedido> listarDeUsuario(String username) {
        return pedidoRepository.findByUsuarioUsernameOrderByFechaDesc(username);
    }

    @Override
    public Pedido buscarDeUsuario(Long id, String username) {
        return pedidoRepository.findByIdAndUsuarioUsername(id, username)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));
    }
}
