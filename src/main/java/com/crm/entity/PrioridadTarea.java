package com.crm.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "prioridad_tarea")
@Getter
@Setter
@NoArgsConstructor
public class PrioridadTarea {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String nombre;

  private String color;

  public PrioridadTarea(String nombre, String color) {
    this.nombre = nombre;
    this.color = color;
  }
}
