package com.crm.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OportunidadReporte {

  private Long id;
  private String nombre;
  private String descripcion;
  private BigDecimal monto;
  private String estado;
  private String color;
  private LocalDate fechaCreacion;
  private LocalDate fechaCierre;
  private String cliente;
  private String vendedor;

  public OportunidadReporte() {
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

  public String getDescripcion() {
    return descripcion;
  }

  public void setDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public BigDecimal getMonto() {
    return monto;
  }

  public void setMonto(BigDecimal monto) {
    this.monto = monto;
  }

  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }

  public LocalDate getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(LocalDate fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }

  public LocalDate getFechaCierre() {
    return fechaCierre;
  }

  public void setFechaCierre(LocalDate fechaCierre) {
    this.fechaCierre = fechaCierre;
  }

  public String getCliente() {
    return cliente;
  }

  public void setCliente(String cliente) {
    this.cliente = cliente;
  }

  public String getVendedor() {
    return vendedor;
  }

  public void setVendedor(String vendedor) {
    this.vendedor = vendedor;
  }
}
