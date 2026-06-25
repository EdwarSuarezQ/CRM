package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

}