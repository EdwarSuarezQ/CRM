package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.entity.Vendedor;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

}
