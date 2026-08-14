package com.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vendedores")
@Getter
@Setter
@NoArgsConstructor
public class Vendedor {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "El nombre es obligatorio")
  private String nombre;

  @Email(message = "Correo inválido")
  private String correo;

  private String telefono;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "estado_id")
  private EstadoVendedor estado;

  @Transient
  private String estadoNombre;
}
