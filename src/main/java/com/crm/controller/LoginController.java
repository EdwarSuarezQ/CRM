package com.crm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

  @GetMapping({"/login", "/Login", "/LOGIN"})
  public String login() {
    return "login";
  }

  @GetMapping("/error/403")
  public String accesoDenegado() {
    return "error/403";
  }
}
