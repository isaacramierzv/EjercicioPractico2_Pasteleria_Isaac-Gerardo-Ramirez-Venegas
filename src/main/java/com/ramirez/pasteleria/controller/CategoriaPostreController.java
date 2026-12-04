package com.ramirez.pasteleria.controller;

import com.ramirez.pasteleria.domain.CategoriaPostre;
import com.ramirez.pasteleria.service.CategoriaPostreService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// /categorias/** ya exige rol ADMIN en SecurityConfig
@Controller
@RequestMapping("/categorias")
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaService;

    public CategoriaPostreController(CategoriaPostreService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        return "categorias/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("categoria", new CategoriaPostre());
        return "categorias/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("categoria", categoriaService.buscar(id));
        return "categorias/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("categoria") CategoriaPostre categoria,
                          BindingResult resultado,
                          RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return "categorias/form";
        }
        boolean esNueva = categoria.getId() == null;
        try {
            categoriaService.guardar(categoria);
        } catch (DataIntegrityViolationException e) {
            resultado.rejectValue("nombre", "duplicado", "Ya existe una categoría con ese nombre");
            return "categorias/form";
        }
        redirect.addFlashAttribute("mensaje", esNueva ? "Categoría agregada" : "Categoría modificada");
        return "redirect:/categorias";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            categoriaService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Categoría eliminada");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "No se puede eliminar: la categoría tiene postres asociados. Desactívala en su lugar.");
        }
        return "redirect:/categorias";
    }
}
