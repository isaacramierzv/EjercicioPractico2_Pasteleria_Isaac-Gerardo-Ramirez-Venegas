package com.ramirez.pasteleria.controller;

import com.ramirez.pasteleria.dto.VentaPostreDTO;
import com.ramirez.pasteleria.service.CategoriaPostreService;
import com.ramirez.pasteleria.service.ConsultaService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;
    private final CategoriaPostreService categoriaService;

    public ConsultaController(ConsultaService consultaService, CategoriaPostreService categoriaService) {
        this.consultaService = consultaService;
        this.categoriaService = categoriaService;
    }

    // Público: consulta derivada (por categoría) y consulta JPQL (por rango de precio)
    @GetMapping("/postres")
    public String consultarPostres(@RequestParam(required = false) Long categoriaId,
                                   @RequestParam(required = false) BigDecimal precioMin,
                                   @RequestParam(required = false) BigDecimal precioMax,
                                   Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("categoriaId", categoriaId);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);

        if (categoriaId != null) {
            model.addAttribute("porCategoria", consultaService.postresActivosPorCategoria(categoriaId));
        }
        if (precioMin != null && precioMax != null) {
            if (precioMin.compareTo(precioMax) > 0) {
                model.addAttribute("error", "El precio mínimo no puede ser mayor que el máximo");
            } else {
                model.addAttribute("porPrecio", consultaService.postresDisponiblesPorPrecio(precioMin, precioMax));
            }
        }
        return "consultas/postres";
    }

    // Solo ADMIN: reporte de ventas (SQL nativa)
    @GetMapping("/reporte")
    public String reporteVentas(@RequestParam(required = false) String generar, Model model) {
        if (generar != null) {
            List<VentaPostreDTO> ventas = consultaService.reporteVentas();
            BigDecimal granTotal = ventas.stream()
                    .map(VentaPostreDTO::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            model.addAttribute("ventas", ventas);
            model.addAttribute("granTotal", granTotal);
        }
        return "consultas/reporte";
    }
}
