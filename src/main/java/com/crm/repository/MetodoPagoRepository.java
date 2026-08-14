package com.crm.repository;

import com.crm.entity.MetodoPago;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Long> {
  Optional<MetodoPago> findByNombre(String nombre);
}
