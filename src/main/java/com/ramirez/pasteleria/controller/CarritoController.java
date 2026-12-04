package com.ramirez.pasteleria.controller;

import com.ramirez.pasteleria.domain.Pedido;
import com.ramirez.pasteleria.service.CarritoService;
import com.ramirez.pasteleria.service.PedidoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// /carrito/** exige rol CLIENTE en SecurityConfig. La lógica vive en los servicios.
@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final PedidoService pedidoService;

    public CarritoController(CarritoService carritoService, PedidoService pedidoService) {
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("resumen", carritoService.resumen());
        return "carrito/ver";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Long postreId,
                          @RequestParam(defaultValue = "1") int cantidad,
                          RedirectAttributes redirect) {
        try {
            carritoService.agregar(postreId, cantidad);
            redirect.addFlashAttribute("mensaje", "Postre agregado al carrito");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/postres/catalogo";
    }

    @PostMapping("/cambiar")
    public String cambiar(@RequestParam Long postreId,
                          @RequestParam int cantidad,
                          RedirectAttributes redirect) {
        try {
            carritoService.cambiarCantidad(postreId, cantidad);
            redirect.addFlashAttribute("mensaje", "Cantidad actualizada");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Long postreId, RedirectAttributes redirect) {
        carritoService.quitar(postreId);
        redirect.addFlashAttribute("mensaje", "Postre eliminado del carrito");
        return "redirect:/carrito";
    }

    @PostMapping("/confirmar")
    public String confirmar(Principal principal, RedirectAttributes redirect) {
        try {
            Pedido pedido = pedidoService.confirmar(principal.getName());
            redirect.addFlashAttribute("mensaje", "¡Pedido #" + pedido.getId() + " realizado con éxito!");
            return "redirect:/pedidos/" + pedido.getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito";
        }
    }
}
