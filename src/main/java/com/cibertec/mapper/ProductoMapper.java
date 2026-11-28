package com.cibertec.mapper;

import com.cibertec.dto.ProductoDTO;
import com.cibertec.entity.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public ProductoDTO toDTO(Producto entity) {
        ProductoDTO dto = new ProductoDTO();
        dto.setIdProducto(entity.getIdProducto());
        dto.setNombre(entity.getNombre());
        dto.setPrecioUnitario(entity.getPrecioUnitario());
        dto.setStockMinimo(entity.getStockMinimo());
        dto.setStockTotal(entity.getStockTotal());
        dto.setIdCategoria(entity.getCategoria().getIdCategoria());
        dto.setNombreCategoria(entity.getCategoria().getNombreCategoria());
        return dto;
    }
}
