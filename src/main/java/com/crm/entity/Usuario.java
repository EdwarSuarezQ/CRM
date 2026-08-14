package com.crm.entity;

import jakarta.persistence.*;
import jakarta.persistence.PostLoad;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "El username es obligatorio")
  private String username;

  @NotBlank(message = "La contraseña es obligatoria")
  private String password;

  @ManyToOne
  @JoinColumn(name = "rol_id")
  private Rol rol;

  @ManyToOne
  @JoinColumn(name = "vendedor_id")
  private Vendedor vendedor;

  @Transient
  private Long rolId;

  public void setRol(Rol rol) {
    this.rol = rol;
    if (rol != null) {
      this.rolId = rol.getId();
    }
  }

  @PostLoad
  private void sincronizarIds() {
    if (this.rol != null) {
      this.rolId = this.rol.getId();
    }
  }
}
