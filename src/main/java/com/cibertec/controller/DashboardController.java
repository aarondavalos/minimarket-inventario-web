package com.cibertec.controller;

import com.cibertec.dto.DashboardResumenDTO;
import com.cibertec.dto.LoteDTO;
import com.cibertec.entity.Usuario;
import com.cibertec.service.LoteVencimientoService;
import com.cibertec.service.MovimientoService;
import com.cibertec.service.WhatsAppService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private LoteVencimientoService loteService;

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private WhatsAppService whatsAppService;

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
        model.addAttribute("estadoActual", estado);
        return "dashboard";
    }

    @PostMapping("/dashboard/enviar-alerta")
    public String enviarAlertaWhatsApp(HttpSession session, RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        DashboardResumenDTO resumen = loteService.obtenerResumenDashboard();
        List<LoteDTO> lotesRojos = loteService.listarLotesActivos("ROJO");
        List<LoteDTO> lotesAmarillos = loteService.listarLotesActivos("AMARILLO");

        StringBuilder msg = new StringBuilder();
        msg.append("*ALERTA DE INVENTARIO FEFO - MINIMARKET*\n\n");
        msg.append("*Resumen actual:*\n");
        msg.append("- Alerta Roja (< 7 dias): ").append(resumen.getTotalRojo()).append(" lotes\n");
        msg.append("- Alerta Amarilla (7-15 dias): ").append(resumen.getTotalAmarillo()).append(" lotes\n");
        msg.append("- Stock Optimo (> 15 dias): ").append(resumen.getTotalVerde()).append(" lotes\n");

        if (!lotesRojos.isEmpty()) {
            msg.append("\n*URGENTE - Retiro o liquidacion (ROJO):*\n");
            int limite = Math.min(lotesRojos.size(), 5);
            for (int i = 0; i < limite; i++) {
                LoteDTO l = lotesRojos.get(i);
                msg.append("- ")
                        .append(l.getNombreProducto())
                        .append(" (Lote ").append(l.getCodigoLote()).append("): ")
                        .append(l.getCantidad()).append(" unid. | Vence: ")
                        .append(l.getFechaVencimiento())
                        .append(" (").append(l.getDiasRestantes()).append(" dias)\n");
            }
            if (lotesRojos.size() > 5) {
                msg.append("... y ").append(lotesRojos.size() - 5).append(" lotes rojos mas.\n");
            }
        }

        if (!lotesAmarillos.isEmpty()) {
            msg.append("\n*PROXIMOS A VENCER - Promocion (AMARILLO):*\n");
            int limite = Math.min(lotesAmarillos.size(), 5);
            for (int i = 0; i < limite; i++) {
                LoteDTO l = lotesAmarillos.get(i);
                msg.append("- ")
                        .append(l.getNombreProducto())
                        .append(" (Lote ").append(l.getCodigoLote()).append("): ")
                        .append(l.getCantidad()).append(" unid. | ")
                        .append(l.getDiasRestantes()).append(" dias\n");
            }
            if (lotesAmarillos.size() > 5) {
                msg.append("... y ").append(lotesAmarillos.size() - 5).append(" lotes amarillos mas.\n");
            }
        }

        if (lotesRojos.isEmpty() && lotesAmarillos.isEmpty()) {
            msg.append("\nNo hay lotes criticos ni proximos a vencer en este momento.");
        }

        boolean enviado = whatsAppService.enviarMensaje(msg.toString());
        if (enviado) {
            redirectAttributes.addFlashAttribute("alertaOk",
                    "Reporte de alertas enviado correctamente por WhatsApp.");
        } else {
            redirectAttributes.addFlashAttribute("alertaError",
                    "No se pudo enviar la alerta por WhatsApp. Verifica las variables de Vonage en el servidor.");
        }

        return "redirect:/dashboard";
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
