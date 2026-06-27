package com.crm.service;

import com.crm.entity.Usuario;
import com.crm.entity.Vendedor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserContextService {

  @Autowired
  private UsuarioService usuarioService;

  public Usuario obtenerUsuarioActual() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()
        || authentication instanceof AnonymousAuthenticationToken) {
      return null;
    }
    return usuarioService.buscarPorUsername(authentication.getName());
  }

  public String obtenerRolActual() {
    Usuario usuario = obtenerUsuarioActual();
    if (usuario == null || usuario.getRol() == null) {
      return "";
    }
    return usuario.getRol().getNombre();
  }

  public boolean esAdmin() {
    return "ADMIN".equals(obtenerRolActual());
  }

  public boolean esGerente() {
    return "GERENTE".equals(obtenerRolActual());
  }

  public boolean esVendedor() {
    return "VENDEDOR".equals(obtenerRolActual());
  }

  public boolean puedeVerTodo() {
    return esAdmin() || esGerente();
  }

  public Vendedor obtenerVendedorActual() {
    Usuario usuario = obtenerUsuarioActual();
    if (usuario == null) {
      return null;
    }
    return usuario.getVendedor();
  }

  public boolean perteneceAlVendedor(Vendedor vendedor) {
    Vendedor vendedorActual = obtenerVendedorActual();
    return vendedorActual != null && vendedor != null && vendedorActual.getId().equals(vendedor.getId());
  }
}
