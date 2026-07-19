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

  private String estado;

  private String prioridad;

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

  @PostLoad
  private void sincronizarIds() {
    if (this.vendedor != null) {
      this.vendedorId = this.vendedor.getId();
    }
  }
}
