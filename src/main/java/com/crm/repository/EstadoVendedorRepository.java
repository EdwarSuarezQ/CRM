package com.crm.repository;

import com.crm.entity.EstadoVendedor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoVendedorRepository extends JpaRepository<EstadoVendedor, Long> {
  Optional<EstadoVendedor> findByNombre(String nombre);
}
