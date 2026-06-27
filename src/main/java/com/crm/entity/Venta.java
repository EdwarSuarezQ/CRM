package com.crm.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ventas")
public class Venta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String codigo;

  private LocalDate fechaVenta;

  private BigDecimal monto;

  private String estado;

  private String metodoPago;

  private String observaciones;

  @ManyToOne
  @JoinColumn(name = "cliente_id")
  private Cliente cliente;

  @ManyToOne
  @JoinColumn(name = "vendedor_id")
  private Vendedor vendedor;

  @ManyToOne
  @JoinColumn(name = "oportunidad_id")
  private Oportunidad oportunidad;

  @Transient
  private Long clienteId;

  @Transient
  private Long vendedorId;

  @Transient
  private Long oportunidadId;

  public Venta() {
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getCodigo() {
    return codigo;
  }

  public void setCodigo(String codigo) {
    this.codigo = codigo;
  }

  public LocalDate getFechaVenta() {
    return fechaVenta;
  }

  public void setFechaVenta(LocalDate fechaVenta) {
    this.fechaVenta = fechaVenta;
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

  public String getMetodoPago() {
    return metodoPago;
  }

  public void setMetodoPago(String metodoPago) {
    this.metodoPago = metodoPago;
  }

  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }

  public Cliente getCliente() {
    return cliente;
  }

  public void setCliente(Cliente cliente) {
    this.cliente = cliente;
    if (cliente != null) {
      this.clienteId = cliente.getId();
    }
  }

  public Vendedor getVendedor() {
    return vendedor;
  }

  public void setVendedor(Vendedor vendedor) {
    this.vendedor = vendedor;
    if (vendedor != null) {
      this.vendedorId = vendedor.getId();
    }
  }

  public Oportunidad getOportunidad() {
    return oportunidad;
  }

  public void setOportunidad(Oportunidad oportunidad) {
    this.oportunidad = oportunidad;
    if (oportunidad != null) {
      this.oportunidadId = oportunidad.getId();
    }
  }

  public Long getClienteId() {
    if (clienteId == null && cliente != null) {
      return cliente.getId();
    }
    return clienteId;
  }

  public void setClienteId(Long clienteId) {
    this.clienteId = clienteId;
  }

  public Long getVendedorId() {
    if (vendedorId == null && vendedor != null) {
      return vendedor.getId();
    }
    return vendedorId;
  }

  public void setVendedorId(Long vendedorId) {
    this.vendedorId = vendedorId;
  }

  public Long getOportunidadId() {
    if (oportunidadId == null && oportunidad != null) {
      return oportunidad.getId();
    }
    return oportunidadId;
  }

  public void setOportunidadId(Long oportunidadId) {
    this.oportunidadId = oportunidadId;
  }
}
