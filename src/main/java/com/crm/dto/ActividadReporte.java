package com.crm.dto;

import java.time.LocalDateTime;

public class ActividadReporte {

  private Long id;
  private String tipo;
  private String descripcion;
  private LocalDateTime fecha;
  private String resultado;
  private String oportunidad;
  private String vendedor;

  public ActividadReporte() {
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTipo() {
    return tipo;
  }

  public void setTipo(String tipo) {
    this.tipo = tipo;
  }

  public String getDescripcion() {
    return descripcion;
  }

  public void setDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public LocalDateTime getFecha() {
    return fecha;
  }

  public void setFecha(LocalDateTime fecha) {
    this.fecha = fecha;
  }

  public String getResultado() {
    return resultado;
  }

  public void setResultado(String resultado) {
    this.resultado = resultado;
  }

  public String getOportunidad() {
    return oportunidad;
  }

  public void setOportunidad(String oportunidad) {
    this.oportunidad = oportunidad;
  }

  public String getVendedor() {
    return vendedor;
  }

  public void setVendedor(String vendedor) {
    this.vendedor = vendedor;
  }
}
