package com.cibertec.service;

import com.cibertec.dto.LoteDTO;
import com.cibertec.dto.ProductoDTO;
import com.cibertec.entity.Producto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertaService {

    @Value("${app.whatsapp.phone:51976178381}")
    private String defaultPhone;

    @Value("${app.whatsapp.apikey:}")
    private String callMeBotApiKey;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private LoteVencimientoService loteService;

    public String getDefaultPhone() {
        return defaultPhone;
    }

    public boolean isAutoWhatsAppActivo() {
        return callMeBotApiKey != null && !callMeBotApiKey.isBlank();
    }

    public List<ProductoDTO> listarProductosBajoStockMinimo() {
        return productoService.listarTodosDTO().stream()
                .filter(p -> p.getStockTotal() <= p.getStockMinimo())
                .collect(Collectors.toList());
    }

    public List<LoteDTO> listarLotesCriticosRojo() {
        return loteService.listarLotesActivos("ROJO");
    }

    public String generarMensajeConsolidadoWhatsApp() {
        List<LoteDTO> rojos = listarLotesCriticosRojo();
        List<ProductoDTO> bajoStock = listarProductosBajoStockMinimo();

        StringBuilder sb = new StringBuilder();
        sb.append("ALERTA AUTOMATICA DE INVENTARIO\n");
        sb.append("InnovaTech Retail - Minimarket\n");
        sb.append("----------------------------------\n");

        sb.append("[ROJO] Proximos a vencer (< 7 dias):\n");
        if (rojos.isEmpty()) {
            sb.append("- Ningun lote en estado critico.\n");
        } else {
            for (LoteDTO l : rojos) {
                sb.append("- ").append(l.getCodigoLote())
                  .append(" ").append(l.getNombreProducto())
                  .append(" (").append(l.getCantidad()).append(" u.) -> ")
                  .append(l.getDiasRestantes()).append(" dias\n");
            }
        }

        sb.append("\n[STOCK MINIMO] Reponer urgente:\n");
        if (bajoStock.isEmpty()) {
            sb.append("- Todos los productos sobre el stock minimo.\n");
        } else {
            for (ProductoDTO p : bajoStock) {
                sb.append("- ").append(p.getNombre())
                  .append(": ").append(p.getStockTotal()).append(" u. (Min: ")
                  .append(p.getStockMinimo()).append(")\n");
            }
        }

        sb.append("\nAccion: Aplicar promocion y gestionar reposicion.");
        return sb.toString();
    }

    public String generarMensajeAlertaProducto(Producto producto) {
        return "ALERTA AUTOMATICA DE STOCK MINIMO (CU11)\n"
                + "InnovaTech Retail - Minimarket\n"
                + "----------------------------------\n"
                + "Producto: " + producto.getNombre() + "\n"
                + "Stock actual: " + producto.getStockTotal() + " unidades\n"
                + "Stock minimo configurado: " + producto.getStockMinimo() + " unidades\n"
                + "Accion requerida: Gestionar compra / reposicion urgente.";
    }

    public String construirUrlWhatsApp(String telefono, String mensaje) {
        String base = (telefono == null || telefono.isBlank()) ? defaultPhone : telefono;
        String limpio = base.replaceAll("[^0-9]", "");
        if (limpio.length() == 9) {
            limpio = "51" + limpio;
        }
        String encoded = URLEncoder.encode(mensaje, StandardCharsets.UTF_8);
        return "https://wa.me/" + limpio + "?text=" + encoded;
    }

    public boolean enviarAutomaticoCallMeBot(String mensaje) {
        if (!isAutoWhatsAppActivo()) {
            return false;
        }
        try {
            String phone = defaultPhone.replaceAll("[^0-9]", "");
            if (phone.length() == 9) {
                phone = "51" + phone;
            }
            String encoded = URLEncoder.encode(mensaje, StandardCharsets.UTF_8);
            String url = "https://api.callmebot.com/whatsapp.php?phone=" + phone
                    + "&text=" + encoded + "&apikey=" + callMeBotApiKey.trim();

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(6))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() >= 200 && response.statusCode() < 300;
        } catch (Exception e) {
            return false;
        }
    }
}
