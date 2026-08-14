package com.crm.repository;

import com.crm.entity.EstadoVenta;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoVentaRepository extends JpaRepository<EstadoVenta, Long> {
  Optional<EstadoVenta> findByNombre(String nombre);
}
