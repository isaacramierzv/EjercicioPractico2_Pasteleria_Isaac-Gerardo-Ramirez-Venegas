package com.ramirez.pasteleria.service;

import com.ramirez.pasteleria.domain.Pedido;
import java.util.List;

public interface PedidoService {

    Pedido confirmar(String username);

    List<Pedido> listarDeUsuario(String username);

    Pedido buscarDeUsuario(Long id, String username);
}
