/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.controller;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.dto.UsuarioEditDTO;
import com.ramirez.pasteleria.domain.Usuario;
import com.ramirez.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// La ruta /usuarios/** ya exige rol ADMIN en SecurityConfig
@Controller
@RequestMapping("/usuarios")
public class UsuarioAdminController {

    private final UsuarioService usuarioService;

    public UsuarioAdminController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model, Principal principal) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("actual", principal.getName());
        return "usuarios/lista";
    }

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", usuarioService.obtenerParaEditar(id));
        model.addAttribute("roles", usuarioService.listarRoles());
        return "usuarios/editar";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @Valid @ModelAttribute("usuario") UsuarioEditDTO dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
        dto.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("roles", usuarioService.listarRoles());
            return "usuarios/editar";
        }
        try {
            usuarioService.editar(dto);
        } catch (DataIntegrityViolationException e) {
            result.reject("duplicado", "El usuario o el correo ya existen");
            model.addAttribute("roles", usuarioService.listarRoles());
            return "usuarios/editar";
        }
        redirect.addFlashAttribute("mensaje", "Usuario actualizado");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, Principal principal,
                                RedirectAttributes redirect) {
        if (esElMismo(id, principal)) {
            redirect.addFlashAttribute("error", "No puedes desactivar tu propia cuenta");
            return "redirect:/usuarios";
        }
        boolean activo = usuarioService.cambiarEstado(id);
        redirect.addFlashAttribute("mensaje", activo ? "Usuario activado" : "Usuario desactivado");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, Principal principal,
                           RedirectAttributes redirect) {
        if (esElMismo(id, principal)) {
            redirect.addFlashAttribute("error", "No puedes eliminar tu propia cuenta");
            return "redirect:/usuarios";
        }
        try {
            usuarioService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Usuario eliminado");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "No se puede eliminar: el usuario tiene pedidos. Desactívalo en su lugar.");
        }
        return "redirect:/usuarios";
    }

    private boolean esElMismo(Long id, Principal principal) {
        Usuario actual = usuarioService.buscarPorUsername(principal.getName());
        return actual != null && actual.getId().equals(id);
    }
}
