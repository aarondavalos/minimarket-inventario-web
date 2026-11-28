package com.cibertec.controller;

import com.cibertec.entity.Usuario;
import com.cibertec.service.AlertaService;
import com.cibertec.service.LoteVencimientoService;
import com.cibertec.service.MovimientoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {

    @Autowired
    private LoteVencimientoService loteService;

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private AlertaService alertaService;

    @GetMapping("/dashboard")
    public String mostrarDashboard(@RequestParam(defaultValue = "TODOS") String estado,
                                   HttpSession session,
                                   Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        model.addAttribute("usuario", user);
        model.addAttribute("resumen", loteService.obtenerResumenDashboard());
        model.addAttribute("lotes", loteService.listarLotesActivos(estado));
        model.addAttribute("productosBajoStock", alertaService.listarProductosBajoStockMinimo());
        model.addAttribute("estadoActual", estado);
        return "dashboard";
    }

    @GetMapping("/reportes")
    public String mostrarReportes(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        model.addAttribute("usuario", user);
        model.addAttribute("movimientos", movimientoService.listarTodosDTO());
        model.addAttribute("totalVentasUnid", movimientoService.contarUnidadesPorTipo("VENTA"));
        model.addAttribute("totalMermasUnid", movimientoService.contarUnidadesPorTipo("MERMA"));
        model.addAttribute("totalIngresosUnid", movimientoService.contarUnidadesPorTipo("INGRESO"));
        model.addAttribute("valorVentas", movimientoService.calcularValorPorTipo("VENTA"));
        model.addAttribute("valorMermas", movimientoService.calcularValorPorTipo("MERMA"));
        return "reportes";
    }
}
