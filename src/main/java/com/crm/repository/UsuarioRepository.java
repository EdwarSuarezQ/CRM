package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

  Usuario findByUsername(String username);
}
