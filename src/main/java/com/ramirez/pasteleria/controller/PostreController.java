package com.ramirez.pasteleria.controller;

import com.ramirez.pasteleria.domain.Postre;
import com.ramirez.pasteleria.service.CategoriaPostreService;
import com.ramirez.pasteleria.service.PostreService;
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

// /postres/catalogo es público; el resto de /postres/** exige rol ADMIN (ver SecurityConfig)
@Controller
@RequestMapping("/postres")
public class PostreController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaService;

    public PostreController(PostreService postreService, CategoriaPostreService categoriaService) {
        this.postreService = postreService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model) {
        model.addAttribute("postres", postreService.listarCatalogo());
        return "postres/catalogo";
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("postres", postreService.listar());
        return "postres/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("postre", new Postre());
        model.addAttribute("categorias", categoriaService.listar());
        return "postres/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("postre", postreService.buscar(id));
        model.addAttribute("categorias", categoriaService.listar());
        return "postres/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("postre") Postre postre,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes redirect) {
        // La lista desplegable envía solo categoria.id: se valida y se carga la categoría real
        if (postre.getCategoria() == null || postre.getCategoria().getId() == null) {
            resultado.rejectValue("categoria", "requerida", "Seleccione una categoría");
        } else {
            postre.setCategoria(categoriaService.buscar(postre.getCategoria().getId()));
        }
        if (resultado.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listar());
            return "postres/form";
        }
        boolean esNuevo = postre.getId() == null;
        postreService.guardar(postre);
        redirect.addFlashAttribute("mensaje", esNuevo ? "Postre agregado" : "Postre modificado");
        return "redirect:/postres";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            postreService.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Postre eliminado");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "No se puede eliminar: el postre aparece en pedidos. Desactívalo en su lugar.");
        }
        return "redirect:/postres";
    }
}
