package com.cibertec.mapper;

import com.cibertec.dto.MovimientoDTO;
import com.cibertec.entity.Movimiento;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapper {

    public MovimientoDTO toDTO(Movimiento entity) {
        MovimientoDTO dto = new MovimientoDTO();
        dto.setIdMovimiento(entity.getIdMovimiento());
        dto.setIdLote(entity.getLote().getIdLote());
        dto.setCodigoLote(entity.getLote().getCodigoLote());
        dto.setNombreProducto(entity.getProducto().getNombre());
        dto.setNombreUsuario(entity.getUsuario().getNombre());
        dto.setTipo(entity.getTipo());
        dto.setCantidad(entity.getCantidad());
        dto.setObservacion(entity.getObservacion());
        dto.setFechaRegistro(entity.getFechaRegistro());
        return dto;
    }
}
