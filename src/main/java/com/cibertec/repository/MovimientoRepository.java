package com.cibertec.repository;

import com.cibertec.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findAllByOrderByFechaRegistroDesc();
    List<Movimiento> findByTipoOrderByFechaRegistroDesc(String tipo);
}
