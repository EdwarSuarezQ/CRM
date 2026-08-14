package com.crm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tipo_actividad")
@Getter
@Setter
@NoArgsConstructor
public class TipoActividad {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String nombre;

  private String color;

  public TipoActividad(String nombre, String color) {
    this.nombre = nombre;
    this.color = color;
  }
}
