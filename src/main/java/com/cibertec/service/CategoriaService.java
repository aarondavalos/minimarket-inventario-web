package com.cibertec.service;

import com.cibertec.entity.Categoria;
import com.cibertec.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada."));
    }

    public Categoria guardar(String nombreCategoria) {
        if (nombreCategoria == null || nombreCategoria.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el nombre de la categoría.");
        }
        Categoria cat = new Categoria();
        cat.setNombreCategoria(nombreCategoria.trim());
        return categoriaRepository.save(cat);
    }
}
