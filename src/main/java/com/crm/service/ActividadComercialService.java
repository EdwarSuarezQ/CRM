package com.crm.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.ActividadComercial;
import com.crm.repository.ActividadComercialRepository;

@Service
public class ActividadComercialService {

  @Autowired
  private ActividadComercialRepository actividadComercialRepository;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private VendedorService vendedorService;

  public List<ActividadComercial> listarTodos() {
    return actividadComercialRepository.findAll();
  }

  public ActividadComercial guardar(ActividadComercial actividadComercial) {
    return actividadComercialRepository.save(actividadComercial);
  }

  public ActividadComercial guardar(ActividadComercial actividadComercial, Long oportunidadId, Long vendedorId) {
    actividadComercial.setOportunidad(oportunidadId != null ? oportunidadService.buscarPorId(oportunidadId) : null);
    actividadComercial.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    return actividadComercialRepository.save(actividadComercial);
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
