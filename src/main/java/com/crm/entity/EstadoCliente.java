package com.crm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "estado_cliente")
@Getter
@Setter
@NoArgsConstructor
public class EstadoCliente {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String nombre;

  private String color;

  public EstadoCliente(String nombre, String color) {
    this.nombre = nombre;
    this.color = color;
  }
}
