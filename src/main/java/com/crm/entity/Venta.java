package com.crm.entity;

import jakarta.persistence.*;
import jakarta.persistence.PostLoad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ventas")
@Getter
@Setter
@NoArgsConstructor
public class Venta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull(message = "El monto es obligatorio")
  private BigDecimal monto;

  private LocalDate fecha;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "metodo_pago_id")
  private MetodoPago metodoPago;

  @Transient
  private String metodoPagoNombre;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "estado_id")
  private EstadoVenta estado;

  @Transient
  private String estadoNombre;

  private String numeroFactura;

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

  @Transient
  private Long vendedorId;

  public void setVendedor(Vendedor vendedor) {
    this.vendedor = vendedor;
    if (vendedor != null) {
      this.vendedorId = vendedor.getId();
    }
  }

  @ManyToOne
  @JoinColumn(name = "oportunidad_id")
  private Oportunidad oportunidad;

  @Transient
  private Long oportunidadId;

  public void setOportunidad(Oportunidad oportunidad) {
    this.oportunidad = oportunidad;
    if (oportunidad != null) {
      this.oportunidadId = oportunidad.getId();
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
    if (this.oportunidad != null) {
      this.oportunidadId = this.oportunidad.getId();
    }
    if (this.estado != null) {
      this.estadoNombre = this.estado.getNombre();
    }
    if (this.metodoPago != null) {
      this.metodoPagoNombre = this.metodoPago.getNombre();
    }
  }
}
