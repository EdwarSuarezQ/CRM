package com.crm.mapper;

import com.crm.dto.ClienteReporte;
import com.crm.dto.OportunidadReporte;
import com.crm.dto.ProspectoReporte;
import com.crm.dto.TareaReporte;
import com.crm.dto.VentaReporte;
import com.crm.entity.Cliente;
import com.crm.entity.EstadoCliente;
import com.crm.entity.EstadoOportunidad;
import com.crm.entity.EstadoProspecto;
import com.crm.entity.EstadoTarea;
import com.crm.entity.EstadoVenta;
import com.crm.entity.MetodoPago;
import com.crm.entity.Oportunidad;
import com.crm.entity.PrioridadTarea;
import com.crm.entity.Prospecto;
import com.crm.entity.Tarea;
import com.crm.entity.Venta;
import com.crm.entity.Vendedor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReporteMapper {

  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  @Mapping(target = "color", source = "estado", qualifiedByName = "colorEstadoCliente")
  ClienteReporte toClienteDto(Cliente cliente);

  @Mapping(target = "cliente", source = "cliente", qualifiedByName = "nombreCliente")
  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  @Mapping(target = "color", source = "estado", qualifiedByName = "colorEstado")
  OportunidadReporte toOportunidadDto(Oportunidad oportunidad);

  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  ProspectoReporte toProspectoDto(Prospecto prospecto);

  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  TareaReporte toTareaDto(Tarea tarea);

  @Mapping(target = "cliente", source = "cliente", qualifiedByName = "nombreCliente")
  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  @Mapping(target = "oportunidad", source = "oportunidad", qualifiedByName = "nombreOportunidad")
  @Mapping(target = "fecha", source = "fecha", defaultExpression = "java(java.time.LocalDate.now())")
  VentaReporte toVentaReporteDto(Venta venta);

  default String mapEstado(EstadoCliente e) {
    return e != null ? e.getNombre() : null;
  }

  default String mapEstado(EstadoOportunidad e) {
    return e != null ? e.getNombre() : null;
  }

  @org.mapstruct.Named("colorEstado")
  default String colorEstado(EstadoOportunidad e) {
    return e != null ? e.getColor() : "";
  }

  @org.mapstruct.Named("colorEstadoCliente")
  default String colorEstadoCliente(EstadoCliente e) {
    return e != null ? e.getColor() : "";
  }

  default String mapEstado(EstadoProspecto e) {
    return e != null ? e.getNombre() : null;
  }

  default String mapEstado(EstadoTarea e) {
    return e != null ? e.getNombre() : null;
  }

  default String mapEstado(EstadoVenta e) {
    return e != null ? e.getNombre() : null;
  }

  default String mapEstado(PrioridadTarea e) {
    return e != null ? e.getNombre() : null;
  }

  default String mapEstado(MetodoPago e) {
    return e != null ? e.getNombre() : null;
  }

  @org.mapstruct.Named("nombreVendedor")
  default String nombreVendedor(Vendedor vendedor) {
    return vendedor != null ? vendedor.getNombre() : "N/A";
  }

  @org.mapstruct.Named("nombreCliente")
  default String nombreCliente(Cliente cliente) {
    return cliente != null ? cliente.getNombre() : "N/A";
  }

  @org.mapstruct.Named("nombreOportunidad")
  default String nombreOportunidad(Oportunidad oportunidad) {
    return oportunidad != null ? oportunidad.getNombre() : "N/A";
  }
}
