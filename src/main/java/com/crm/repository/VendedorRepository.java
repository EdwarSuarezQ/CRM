package com.crm.repository;

import com.crm.entity.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

  Vendedor findByCorreo(String correo);
}
