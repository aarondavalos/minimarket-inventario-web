package com.cibertec.service;

import com.cibertec.dto.ProductoDTO;
import com.cibertec.entity.Categoria;
import com.cibertec.entity.Producto;
import com.cibertec.mapper.ProductoMapper;
import com.cibertec.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ProductoMapper productoMapper;

    public List<ProductoDTO> listarTodosDTO() {
        return productoRepository.findAllByOrderByNombreAsc()
                .stream()
                .map(productoMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<Producto> listarEntidades() {
        return productoRepository.findAllByOrderByNombreAsc();
    }

    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
    }

    public Producto guardarNuevo(String nombre, Long idCategoria, BigDecimal precioUnitario, Integer stockMinimo) {
        if (nombre == null || nombre.isBlank() || idCategoria == null || precioUnitario == null || stockMinimo == null) {
            throw new IllegalArgumentException("Debe completar todos los campos obligatorios.");
        }
        if (precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor a cero.");
        }
        if (stockMinimo < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo.");
        }
        Categoria categoria = categoriaService.buscarPorId(idCategoria);
        Producto p = new Producto();
        p.setNombre(nombre.trim());
        p.setCategoria(categoria);
        p.setPrecioUnitario(precioUnitario);
        p.setStockMinimo(stockMinimo);
        p.setStockTotal(0);
        return productoRepository.save(p);
    }

    public Producto actualizar(Producto producto) {
        return productoRepository.save(producto);
    }
}
