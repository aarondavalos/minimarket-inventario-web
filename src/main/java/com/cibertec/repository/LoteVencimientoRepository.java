package com.cibertec.repository;

import com.cibertec.entity.LoteVencimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LoteVencimientoRepository extends JpaRepository<LoteVencimiento, Long> {
    List<LoteVencimiento> findByCantidadGreaterThanOrderByFechaVencimientoAsc(Integer cantidad);
    List<LoteVencimiento> findByEstadoAlertaAndCantidadGreaterThanOrderByFechaVencimientoAsc(String estadoAlerta, Integer cantidad);
}
