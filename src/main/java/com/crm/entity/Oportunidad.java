package com.crm.entity;

import jakarta.persistence.*;
import jakarta.persistence.PostLoad;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "oportunidades")
@Getter
@Setter
@NoArgsConstructor
public class Oportunidad {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "El nombre es obligatorio")
  private String nombre;

  private String descripcion;

  private BigDecimal monto;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "estado_id")
  private EstadoOportunidad estado;

  @Transient
  private String estadoNombre;

  private LocalDate fechaCreacion;

  private LocalDate fechaCierre;

  @Transient
  private Long clienteId;

  @Transient
  private Long vendedorId;

  @ManyToOne
  @JoinColumn(name = "cliente_id")
  private Cliente cliente;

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
    if (this.cliente != null) {
      this.clienteId = this.cliente.getId();
    }
    if (this.vendedor != null) {
      this.vendedorId = this.vendedor.getId();
    }
    if (this.estado != null) {
      this.estadoNombre = this.estado.getNombre();
    }
  }
}
