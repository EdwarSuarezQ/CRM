package com.crm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "actividades_comerciales")
public class ActividadComercial {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String tipo;

  private String descripcion;

  private LocalDateTime fecha;

  private String resultado;

  @Transient
  private Long oportunidadId;

  @Transient
  private Long vendedorId;

  public ActividadComercial() {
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

  public Long getOportunidadId() {
    if (oportunidadId == null && oportunidad != null) {
      return oportunidad.getId();
    }
    return oportunidadId;
  }

  public void setOportunidadId(Long oportunidadId) {
    this.oportunidadId = oportunidadId;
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

  @ManyToOne
  @JoinColumn(name = "oportunidad_id")
  private Oportunidad oportunidad;

  public Oportunidad getOportunidad() {
    return oportunidad;
  }

  public void setOportunidad(Oportunidad oportunidad) {
    this.oportunidad = oportunidad;
    if (oportunidad != null) {
      this.oportunidadId = oportunidad.getId();
    }
  }

  @ManyToOne
  @JoinColumn(name = "vendedor_id")
  private Vendedor vendedor;

  public Vendedor getVendedor() {
    return vendedor;
  }

  public void setVendedor(Vendedor vendedor) {
    this.vendedor = vendedor;
    if (vendedor != null) {
      this.vendedorId = vendedor.getId();
    }
  }
}
