package com.cibertec.service;

import com.cibertec.dto.MovimientoDTO;
import com.cibertec.entity.LoteVencimiento;
import com.cibertec.entity.Movimiento;
import com.cibertec.entity.Producto;
import com.cibertec.entity.Usuario;
import com.cibertec.mapper.MovimientoMapper;
import com.cibertec.repository.LoteVencimientoRepository;
import com.cibertec.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovimientoService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private LoteVencimientoRepository loteRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private MovimientoMapper movimientoMapper;

    @Autowired
    private WhatsAppService whatsAppService;

    public List<MovimientoDTO> listarTodosDTO() {
        return movimientoRepository.findAllByOrderByFechaRegistroDesc()
                .stream()
                .map(movimientoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public Producto registrarSalidaOMerma(Long idLote, Integer cantidad, String tipo, String observacion, Usuario usuario) {
        if (idLote == null || cantidad == null || tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Debe completar todos los campos obligatorios.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        LoteVencimiento lote = loteRepository.findById(idLote)
                .orElseThrow(() -> new IllegalArgumentException("El lote seleccionado no existe."));

        if (cantidad > lote.getCantidad()) {
            throw new IllegalArgumentException("Stock insuficiente en el lote seleccionado.");
        }

        // Descontar del lote
        lote.setCantidad(lote.getCantidad() - cantidad);
        loteRepository.save(lote);

        // Descontar del stock total del producto
        Producto producto = lote.getProducto();
        producto.setStockTotal(Math.max(0, producto.getStockTotal() - cantidad));
        productoService.actualizar(producto);

        // Guardar movimiento
        Movimiento mov = new Movimiento();
        mov.setLote(lote);
        mov.setProducto(producto);
        mov.setUsuario(usuario);
        mov.setTipo(tipo.toUpperCase());
        mov.setCantidad(cantidad);
        mov.setObservacion(observacion != null && !observacion.isBlank() ? observacion.trim() : "Registro de " + tipo);
        mov.setFechaRegistro(LocalDateTime.now());
        movimientoRepository.save(mov);

        // Disparador automatico CU11: alerta real por WhatsApp si Stock Total <= Stock Minimo
        if (producto.getStockTotal() != null && producto.getStockMinimo() != null
                && producto.getStockTotal() <= producto.getStockMinimo()) {
            String alerta = "*ALERTA AUTOMATICA CU11 - STOCK MINIMO*\n\n"
                    + "Producto: " + producto.getNombre() + "\n"
                    + "Movimiento: " + tipo.toUpperCase() + " (-" + cantidad + " unid.)\n"
                    + "Stock actual: " + producto.getStockTotal() + " unid.\n"
                    + "Stock minimo: " + producto.getStockMinimo() + " unid.\n\n"
                    + "Accion requerida: Gestionar reposicion urgente.";
            whatsAppService.enviarMensaje(alerta);
        }

        return producto;
    }

    public BigDecimal calcularValorPorTipo(String tipo) {
        return movimientoRepository.findByTipoOrderByFechaRegistroDesc(tipo).stream()
                .map(m -> m.getProducto().getPrecioUnitario().multiply(BigDecimal.valueOf(m.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int contarUnidadesPorTipo(String tipo) {
        return movimientoRepository.findByTipoOrderByFechaRegistroDesc(tipo).stream()
                .mapToInt(Movimiento::getCantidad)
                .sum();
    }
}
