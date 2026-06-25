package com.crm.config;

import com.crm.entity.Rol;
import com.crm.entity.Usuario;
import com.crm.service.RolService;
import com.crm.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

  @Bean
  CommandLineRunner init(RolService rolService, UsuarioService usuarioService) {
    return args -> {
      if (rolService.listarTodos().isEmpty()) {
        Rol admin = new Rol();
        admin.setNombre("ADMIN");
        rolService.guardar(admin);

        Rol vendedor = new Rol();
        vendedor.setNombre("VENDEDOR");
        rolService.guardar(vendedor);

        Rol gerente = new Rol();
        gerente.setNombre("GERENTE");
        rolService.guardar(gerente);

        Usuario user = new Usuario();
        user.setUsername("admin");
        user.setPassword("admin");
        user.setRol(admin);
        usuarioService.guardar(user);

        Usuario user2 = new Usuario();
        user2.setUsername("vendedor");
        user2.setPassword("vendedor");
        user2.setRol(vendedor);
        usuarioService.guardar(user2);

        Usuario user3 = new Usuario();
        user3.setUsername("gerente");
        user3.setPassword("gerente");
        user3.setRol(gerente);
        usuarioService.guardar(user3);
      }
    };
  }
}
