package com.crm.entity;

import jakarta.persistence.*;
import jakarta.persistence.PostLoad;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "actividades_comerciales")
@Getter
@Setter
@NoArgsConstructor
public class ActividadComercial {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tipo_id")
  private TipoActividad tipo;

  @NotNull(message = "El tipo es obligatorio")
  @Transient
  private String tipoNombre;

  private String descripcion;

  private LocalDateTime fecha;

  private String resultado;

  @Transient
  private Long oportunidadId;

  @Transient
  private Long vendedorId;

  @ManyToOne
  @JoinColumn(name = "oportunidad_id")
  private Oportunidad oportunidad;

  public void setOportunidad(Oportunidad oportunidad) {
    this.oportunidad = oportunidad;
    if (oportunidad != null) {
      this.oportunidadId = oportunidad.getId();
    }
  }

  @ManyToOne
  @JoinColumn(name = "cliente_id")
  private Cliente cliente;

  @Transient
  private Long clienteId;

  public void setCliente(Cliente cliente) {
    this.cliente = cliente;
    if (cliente != null) {
      this.clienteId = cliente.getId();
    }
  }

  @ManyToOne
  @JoinColumn(name = "vendedor_id")
  private Vendedor vendedor;

  public void setVendedor(Vendedor vendedor) {
    this.vendedor = vendedor;
    if (vendedor != null) {
      this.vendedorId = vendedor.getId();
    }
  }

  @PostLoad
  private void sincronizarIds() {
    if (this.oportunidad != null) {
      this.oportunidadId = this.oportunidad.getId();
    }
    if (this.cliente != null) {
      this.clienteId = this.cliente.getId();
    }
    if (this.vendedor != null) {
      this.vendedorId = this.vendedor.getId();
    }
    if (this.tipo != null) {
      try {
        this.tipoNombre = this.tipo.getNombre();
      } catch (org.hibernate.ObjectNotFoundException ex) {
        this.tipo = null;
        this.tipoNombre = null;
      }
    }
  }
}
