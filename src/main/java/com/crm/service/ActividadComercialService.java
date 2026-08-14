package com.crm.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.ActividadComercial;
import com.crm.entity.TipoActividad;
import com.crm.repository.ActividadComercialRepository;
import com.crm.repository.TipoActividadRepository;

@Service
public class ActividadComercialService {

  @Autowired
  private ActividadComercialRepository actividadComercialRepository;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private TipoActividadRepository tipoActividadRepository;

  public List<ActividadComercial> listarTodos() {
    return actividadComercialRepository.findAll();
  }

  public ActividadComercial guardar(ActividadComercial actividadComercial) {
    if (actividadComercial.getTipoNombre() != null && !actividadComercial.getTipoNombre().isBlank()) {
      actividadComercial.setTipo(tipoActividadRepository.findByNombre(actividadComercial.getTipoNombre()).orElse(null));
    }
    return actividadComercialRepository.save(actividadComercial);
  }

  public ActividadComercial guardar(ActividadComercial actividadComercial, Long oportunidadId,
      Long vendedorId, Long clienteId) {
    actividadComercial.setOportunidad(oportunidadId != null ? oportunidadService.buscarPorId(oportunidadId) : null);
    actividadComercial.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    actividadComercial.setCliente(clienteId != null ? clienteService.buscarPorId(clienteId) : null);
    return guardar(actividadComercial);
  }

  public ActividadComercial buscarPorId(Long id) {
    return actividadComercialRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    actividadComercialRepository.deleteById(id);
  }

  public List<ActividadComercial> buscar(String tipo, Long vendedorId,
                                         LocalDate fechaInicio, LocalDate fechaFin) {
    LocalDateTime inicio = (fechaInicio != null) ? fechaInicio.atStartOfDay() : null;
    LocalDateTime fin = (fechaFin != null) ? fechaFin.atTime(LocalTime.MAX) : null;
    return actividadComercialRepository.buscar(
        (tipo != null && !tipo.isBlank()) ? tipo : null,
        vendedorId, inicio, fin);
  }
}
