package com.crm.entity;

import jakarta.persistence.*;
import jakarta.persistence.PostLoad;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tareas")
@Getter
@Setter
@NoArgsConstructor
public class Tarea {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "El título es obligatorio")
  private String titulo;

  private String descripcion;

  private LocalDate fechaVencimiento;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "estado_id")
  private EstadoTarea estado;

  @Transient
  private String estadoNombre;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "prioridad_id")
  private PrioridadTarea prioridad;

  @Transient
  private String prioridadNombre;

  @ManyToOne
  @JoinColumn(name = "vendedor_id")
  private Vendedor vendedor;

  @Transient
  private Long vendedorId;

  @ManyToOne
  @JoinColumn(name = "cliente_id")
  private Cliente cliente;

  @Transient
  private Long clienteId;

  @ManyToOne
  @JoinColumn(name = "oportunidad_id")
  private Oportunidad oportunidad;

  @Transient
  private Long oportunidadId;

  public void setVendedor(Vendedor vendedor) {
    this.vendedor = vendedor;
    if (vendedor != null) {
      this.vendedorId = vendedor.getId();
    }
  }

  public void setCliente(Cliente cliente) {
    this.cliente = cliente;
    if (cliente != null) {
      this.clienteId = cliente.getId();
    }
  }

  public void setOportunidad(Oportunidad oportunidad) {
    this.oportunidad = oportunidad;
    if (oportunidad != null) {
      this.oportunidadId = oportunidad.getId();
    }
  }

  @PostLoad
  private void sincronizarIds() {
    if (this.vendedor != null) {
      this.vendedorId = this.vendedor.getId();
    }
    if (this.cliente != null) {
      this.clienteId = this.cliente.getId();
    }
    if (this.oportunidad != null) {
      this.oportunidadId = this.oportunidad.getId();
    }
    if (this.estado != null) {
      this.estadoNombre = this.estado.getNombre();
    }
    if (this.prioridad != null) {
      this.prioridadNombre = this.prioridad.getNombre();
    }
  }
}
