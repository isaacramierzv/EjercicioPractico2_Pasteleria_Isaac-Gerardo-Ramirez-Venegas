package com.ramirez.pasteleria.controller;

import com.ramirez.pasteleria.service.PedidoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// /pedidos/** exige rol CLIENTE; además el servicio filtra por el usuario autenticado
@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Principal principal, Model model) {
        model.addAttribute("pedidos", pedidoService.listarDeUsuario(principal.getName()));
        return "pedidos/mis-pedidos";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Principal principal,
                          Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("pedido", pedidoService.buscarDeUsuario(id, principal.getName()));
            return "pedidos/detalle";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", "No se encontró el pedido solicitado");
            return "redirect:/pedidos/mis-pedidos";
        }
    }
}
