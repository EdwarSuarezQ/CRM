package com.crm.config;

import com.crm.entity.Usuario;
import com.crm.service.UserContextService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class GlobalModelAttributes {

  @Autowired
  private UserContextService userContextService;

  @ModelAttribute("usuarioActual")
  public Usuario usuarioActual() {
    return userContextService.obtenerUsuarioActual();
  }

  @ModelAttribute("rolActual")
  public String rolActual() {
    return userContextService.obtenerRolActual();
  }

  @ModelAttribute("esAdmin")
  public boolean esAdmin() {
    return userContextService.esAdmin();
  }

  @ModelAttribute("esGerente")
  public boolean esGerente() {
    return userContextService.esGerente();
  }

  @ModelAttribute("esVendedor")
  public boolean esVendedor() {
    return userContextService.esVendedor();
  }

  @ModelAttribute("puedeVerTodo")
  public boolean puedeVerTodo() {
    return userContextService.puedeVerTodo();
  }
}
