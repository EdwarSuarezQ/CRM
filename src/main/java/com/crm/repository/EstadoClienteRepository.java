package com.crm.repository;

import com.crm.entity.EstadoCliente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoClienteRepository extends JpaRepository<EstadoCliente, Long> {
  Optional<EstadoCliente> findByNombre(String nombre);
}
