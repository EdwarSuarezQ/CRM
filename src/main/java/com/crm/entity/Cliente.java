package com.crm.entity;

import jakarta.persistence.*;
import jakarta.persistence.PostLoad;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
public class Cliente {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "El nombre es obligatorio")
  private String nombre;

  @Email(message = "Correo inválido")
  private String correo;

  private String telefono;

  private String empresa;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "estado_id")
  private EstadoCliente estado;

  @Transient
  private String estadoNombre;

  private String interes;

  private Long prospectoOrigenId;

  @Transient
  private Long vendedorId;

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
    if (this.vendedor != null) {
      this.vendedorId = this.vendedor.getId();
    }
    if (this.estado != null) {
      this.estadoNombre = this.estado.getNombre();
    }
  }
}
