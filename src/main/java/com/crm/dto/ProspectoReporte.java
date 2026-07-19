package com.crm.dto;

import java.time.LocalDate;

public class ProspectoReporte {

  private Long id;
  private String nombre;
  private String correo;
  private String telefono;
  private String empresa;
  private String interes;
  private String estado;
  private LocalDate fechaContacto;
  private String vendedor;

  public ProspectoReporte() {
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getCorreo() {
    return correo;
  }

  public void setCorreo(String correo) {
    this.correo = correo;
  }

  public String getTelefono() {
    return telefono;
  }

  public void setTelefono(String telefono) {
    this.telefono = telefono;
  }

  public String getEmpresa() {
    return empresa;
  }

  public void setEmpresa(String empresa) {
    this.empresa = empresa;
  }

  public String getInteres() {
    return interes;
  }

  public void setInteres(String interes) {
    this.interes = interes;
  }

  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

  public LocalDate getFechaContacto() {
    return fechaContacto;
  }

  public void setFechaContacto(LocalDate fechaContacto) {
    this.fechaContacto = fechaContacto;
  }

  public String getVendedor() {
    return vendedor;
  }

  public void setVendedor(String vendedor) {
    this.vendedor = vendedor;
  }
}
