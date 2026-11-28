package com.cibertec.mapper;

import com.cibertec.dto.LoteDTO;
import com.cibertec.entity.LoteVencimiento;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class LoteMapper {

    public LoteDTO toDTO(LoteVencimiento entity) {
        LoteDTO dto = new LoteDTO();
        dto.setIdLote(entity.getIdLote());
        dto.setCodigoLote(entity.getCodigoLote());
        dto.setIdProducto(entity.getProducto().getIdProducto());
        dto.setNombreProducto(entity.getProducto().getNombre());
        dto.setNombreCategoria(entity.getProducto().getCategoria().getNombreCategoria());
        dto.setCantidad(entity.getCantidad());
        dto.setFechaIngreso(entity.getFechaIngreso());
        dto.setFechaVencimiento(entity.getFechaVencimiento());

        long dias = ChronoUnit.DAYS.between(LocalDate.now(), entity.getFechaVencimiento());
        dto.setDiasRestantes(dias);
        dto.setEstadoAlerta(calcularEstado(dias));
        return dto;
    }

    public String calcularEstado(long diasRestantes) {
        if (diasRestantes < 7) {
            return "ROJO";
        } else if (diasRestantes <= 15) {
            return "AMARILLO";
        } else {
            return "VERDE";
        }
    }
}
