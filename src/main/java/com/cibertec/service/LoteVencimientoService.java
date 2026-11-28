package com.cibertec.service;

import com.cibertec.dto.DashboardResumenDTO;
import com.cibertec.dto.LoteDTO;
import com.cibertec.entity.LoteVencimiento;
import com.cibertec.entity.Movimiento;
import com.cibertec.entity.Producto;
import com.cibertec.entity.Usuario;
import com.cibertec.mapper.LoteMapper;
import com.cibertec.repository.LoteVencimientoRepository;
import com.cibertec.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoteVencimientoService {

    @Autowired
    private LoteVencimientoRepository loteRepository;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private LoteMapper loteMapper;

    public List<LoteDTO> listarLotesActivos(String filtroEstado) {
        List<LoteVencimiento> lotes = loteRepository.findByCantidadGreaterThanOrderByFechaVencimientoAsc(0);
        List<LoteDTO> dtos = lotes.stream().map(loteMapper::toDTO).collect(Collectors.toList());
        if (filtroEstado != null && !filtroEstado.isBlank() && !filtroEstado.equalsIgnoreCase("TODOS")) {
            return dtos.stream()
                    .filter(l -> l.getEstadoAlerta().equalsIgnoreCase(filtroEstado))
                    .collect(Collectors.toList());
        }
        return dtos;
    }

    public LoteVencimiento buscarPorId(Long id) {
        return loteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lote no encontrado."));
    }

    public DashboardResumenDTO obtenerResumenDashboard() {
        List<LoteVencimiento> activos = loteRepository.findByCantidadGreaterThanOrderByFechaVencimientoAsc(0);
        DashboardResumenDTO resumen = new DashboardResumenDTO();
        long rojo = 0, amarillo = 0, verde = 0;
        BigDecimal valorRiesgo = BigDecimal.ZERO;

        for (LoteVencimiento lote : activos) {
            long dias = ChronoUnit.DAYS.between(LocalDate.now(), lote.getFechaVencimiento());
            String estado = loteMapper.calcularEstado(dias);
            if ("ROJO".equals(estado)) {
                rojo++;
                valorRiesgo = valorRiesgo.add(
                        lote.getProducto().getPrecioUnitario().multiply(BigDecimal.valueOf(lote.getCantidad())));
            } else if ("AMARILLO".equals(estado)) {
                amarillo++;
            } else {
                verde++;
            }
        }

        long stockBajo = productoService.listarEntidades().stream()
                .filter(p -> p.getStockTotal() <= p.getStockMinimo())
                .count();

        resumen.setTotalRojo(rojo);
        resumen.setTotalAmarillo(amarillo);
        resumen.setTotalVerde(verde);
        resumen.setStockBajo(stockBajo);
        resumen.setValorEnRiesgo(valorRiesgo);
        return resumen;
    }

    @Transactional
    public LoteVencimiento registrarLote(Long idProducto, String codigoLote, Integer cantidad,
                                         LocalDate fechaVencimiento, Usuario usuario) {
        // Flujo Alterno 1: Campos vacíos
        if (idProducto == null || codigoLote == null || codigoLote.isBlank()
                || cantidad == null || fechaVencimiento == null) {
            throw new IllegalArgumentException("Debe completar todos los campos obligatorios.");
        }
        // Validación de cantidad
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad ingresada debe ser mayor a cero.");
        }
        // Flujo Alterno 2: Fecha de vencimiento pasada o actual
        if (!fechaVencimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("El producto ingresado ya está caducado.");
        }

        Producto producto = productoService.buscarPorId(idProducto);
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
        String estadoAlerta = loteMapper.calcularEstado(dias);

        LoteVencimiento lote = new LoteVencimiento();
        lote.setCodigoLote(codigoLote.trim().toUpperCase());
        lote.setProducto(producto);
        lote.setCantidad(cantidad);
        lote.setFechaIngreso(LocalDate.now());
        lote.setFechaVencimiento(fechaVencimiento);
        lote.setEstadoAlerta(estadoAlerta);
        LoteVencimiento guardado = loteRepository.save(lote);

        // Actualizar stock del producto (Post-condición ECUS05)
        producto.setStockTotal(producto.getStockTotal() + cantidad);
        productoService.actualizar(producto);

        // Registrar movimiento de INGRESO
        Movimiento mov = new Movimiento();
        mov.setLote(guardado);
        mov.setProducto(producto);
        mov.setUsuario(usuario);
        mov.setTipo("INGRESO");
        mov.setCantidad(cantidad);
        mov.setObservacion("Ingreso de lote " + guardado.getCodigoLote());
        mov.setFechaRegistro(LocalDateTime.now());
        movimientoRepository.save(mov);

        return guardado;
    }
}
