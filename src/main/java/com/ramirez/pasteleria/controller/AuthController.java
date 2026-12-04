/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.controller;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.dto.UsuarioRegistroDTO;
import com.ramirez.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("usuario", new UsuarioRegistroDTO());
        return "registro";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("usuario") UsuarioRegistroDTO dto,
                            BindingResult result,
                            RedirectAttributes redirect) {

        if (!result.hasFieldErrors("username") && usuarioService.usernameExiste(dto.getUsername())) {
            result.rejectValue("username", "duplicado", "Ese nombre de usuario ya existe");
        }
        if (!result.hasFieldErrors("email") && usuarioService.emailExiste(dto.getEmail())) {
            result.rejectValue("email", "duplicado", "Ese correo ya está registrado");
        }
        if (result.hasErrors()) {
            return "registro";
        }

        try {
            usuarioService.registrar(dto);
        } catch (Exception e) {
            result.reject("error", "No se pudo completar el registro: " + e.getMessage());
            return "registro";
        }

        redirect.addFlashAttribute("mensaje",
                "Registro exitoso. Revisa tu correo para activar la cuenta.");
        return "redirect:/login";
    }

    @GetMapping("/activar")
    public String activar(@RequestParam String token, RedirectAttributes redirect) {
        if (usuarioService.activar(token)) {
            redirect.addFlashAttribute("mensaje", "Cuenta activada. Ya puedes iniciar sesión.");
        } else {
            redirect.addFlashAttribute("error", "El enlace de activación no es válido o ya fue usado.");
        }
        return "redirect:/login";
    }
}
