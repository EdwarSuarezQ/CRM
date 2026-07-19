package com.crm.mapper;

import com.crm.dto.VentaReporte;
import com.crm.entity.Cliente;
import com.crm.entity.Oportunidad;
import com.crm.entity.Venta;
import com.crm.entity.Vendedor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface VentaReporteMapper {

  @Mapping(target = "cliente", source = "cliente", qualifiedByName = "nombreCliente")
  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  @Mapping(target = "oportunidad", source = "oportunidad", qualifiedByName = "nombreOportunidad")
  @Mapping(target = "fecha", source = "fecha", defaultExpression = "java(java.time.LocalDate.now())")
  VentaReporte toDto(Venta venta);

  @Named("nombreCliente")
  default String nombreCliente(Cliente cliente) {
    return cliente != null ? cliente.getNombre() : "N/A";
  }

  @Named("nombreVendedor")
  default String nombreVendedor(Vendedor vendedor) {
    return vendedor != null ? vendedor.getNombre() : "N/A";
  }

  @Named("nombreOportunidad")
  default String nombreOportunidad(Oportunidad oportunidad) {
    return oportunidad != null ? oportunidad.getNombre() : "N/A";
  }
}
