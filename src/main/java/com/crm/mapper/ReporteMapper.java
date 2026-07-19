package com.crm.mapper;

import com.crm.dto.ActividadReporte;
import com.crm.dto.ClienteReporte;
import com.crm.dto.OportunidadReporte;
import com.crm.dto.ProspectoReporte;
import com.crm.dto.RolReporte;
import com.crm.dto.TareaReporte;
import com.crm.dto.UsuarioReporte;
import com.crm.dto.VendedorReporte;
import com.crm.entity.ActividadComercial;
import com.crm.entity.Cliente;
import com.crm.entity.Oportunidad;
import com.crm.entity.Prospecto;
import com.crm.entity.Rol;
import com.crm.entity.Tarea;
import com.crm.entity.Usuario;
import com.crm.entity.Vendedor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReporteMapper {

  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  ClienteReporte toClienteDto(Cliente cliente);

  @Mapping(target = "cliente", source = "cliente", qualifiedByName = "nombreCliente")
  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  OportunidadReporte toOportunidadDto(Oportunidad oportunidad);

  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  ProspectoReporte toProspectoDto(Prospecto prospecto);

  @Mapping(target = "oportunidad", source = "oportunidad", qualifiedByName = "nombreOportunidad")
  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  ActividadReporte toActividadDto(ActividadComercial actividad);

  @Mapping(target = "vendedor", source = "vendedor", qualifiedByName = "nombreVendedor")
  TareaReporte toTareaDto(Tarea tarea);

  @Mapping(target = "rol", source = "rol", qualifiedByName = "nombreRol")
  UsuarioReporte toUsuarioDto(Usuario usuario);

  VendedorReporte toVendedorDto(Vendedor vendedor);

  RolReporte toRolDto(Rol rol);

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

  @org.mapstruct.Named("nombreRol")
  default String nombreRol(Rol rol) {
    return rol != null ? rol.getNombre() : "N/A";
  }
}
