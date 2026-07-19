package com.crm.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class VentaReporte {

  private Long id;
  private String cliente;
  private BigDecimal monto;
  private LocalDate fecha;
  private String estado;
  private String vendedor;
  private String metodoPago;
  private String oportunidad;
  private String numeroFactura;

  public VentaReporte() {
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getCliente() {
    return cliente;
  }

  public void setCliente(String cliente) {
    this.cliente = cliente;
  }

  public BigDecimal getMonto() {
    return monto;
  }

  public void setMonto(BigDecimal monto) {
    this.monto = monto;
  }

  public LocalDate getFecha() {
    return fecha;
  }

  public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
  }

  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

  public String getVendedor() {
    return vendedor;
  }

  public void setVendedor(String vendedor) {
    this.vendedor = vendedor;
  }

  public String getMetodoPago() {
    return metodoPago;
  }

  public void setMetodoPago(String metodoPago) {
    this.metodoPago = metodoPago;
  }

  public String getOportunidad() {
    return oportunidad;
  }

  public void setOportunidad(String oportunidad) {
    this.oportunidad = oportunidad;
  }

  public String getNumeroFactura() {
    return numeroFactura;
  }

  public void setNumeroFactura(String numeroFactura) {
    this.numeroFactura = numeroFactura;
  }
}
