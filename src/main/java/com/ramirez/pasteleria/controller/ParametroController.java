/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.controller;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.domain.Parametro;
import com.ramirez.pasteleria.service.ParametroService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// /parametros/** ya exige rol ADMIN en SecurityConfig
@Controller
@RequestMapping("/parametros")
public class ParametroController {

    private final ParametroService service;

    public ParametroController(ParametroService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("parametros", service.listar());
        model.addAttribute("protegidas", service.clavesProtegidas());
        return "parametros/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("parametro", new Parametro());
        model.addAttribute("esEdicion", false);
        return "parametros/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("parametro", service.buscar(id));
        model.addAttribute("esEdicion", true);
        return "parametros/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("parametro") Parametro parametro,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirect) {

        boolean esEdicion = parametro.getId() != null;

        // clave única (solo al crear; en edición la clave no cambia)
        if (!esEdicion && !result.hasFieldErrors("clave")
                && service.claveExiste(parametro.getClave())) {
            result.rejectValue("clave", "duplicada", "Ya existe un parámetro con esa clave");
        }
        if (result.hasErrors()) {
            model.addAttribute("esEdicion", esEdicion);
            return "parametros/form";
        }

        if (esEdicion) {
            // la clave se toma de la BD para que no se pueda alterar desde el formulario
            Parametro original = service.buscar(parametro.getId());
            parametro.setClave(original.getClave());
        }
        service.guardar(parametro);
        redirect.addFlashAttribute("mensaje", "Parámetro guardado");
        return "redirect:/parametros";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Parámetro eliminado");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/parametros";
    }
}
