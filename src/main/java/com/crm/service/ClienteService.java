package com.crm.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Cliente;
import com.crm.entity.EstadoCliente;
import com.crm.entity.EstadoProspecto;
import com.crm.entity.Prospecto;
import com.crm.repository.ClienteRepository;
import com.crm.repository.EstadoClienteRepository;
import com.crm.repository.EstadoProspectoRepository;

@Service
public class ClienteService {

  @Autowired
  private ClienteRepository clienteRepository;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private EstadoClienteRepository estadoClienteRepository;

  @Autowired
  private EstadoProspectoRepository estadoProspectoRepository;

  public List<Cliente> listarTodos() {
    return clienteRepository.findAll();
  }

  public Cliente guardar(Cliente cliente) {
    resolverEstado(cliente);
    return clienteRepository.save(cliente);
  }

  public Cliente guardar(Cliente cliente, Long vendedorId) {
    cliente.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    resolverEstado(cliente);
    return clienteRepository.save(cliente);
  }

  public Cliente guardarConvertido(Cliente cliente, Long vendedorId, Long prospectoOrigenId,
      ProspectoService prospectoService) {
    cliente.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    cliente.setProspectoOrigenId(prospectoOrigenId);
    if (prospectoOrigenId != null) {
      Prospecto prospecto = prospectoService.buscarPorId(prospectoOrigenId);
      if (prospecto != null) {
        cliente.setInteres(prospecto.getInteres());
        prospecto.setEstado(estadoProspectoRepository.findByNombre("Convertido").orElse(null));
        prospectoService.guardar(prospecto);
      }
    }
    resolverEstado(cliente);
    return clienteRepository.save(cliente);
  }

  private void resolverEstado(Cliente cliente) {
    if (cliente.getEstadoNombre() != null && !cliente.getEstadoNombre().isBlank()) {
      cliente.setEstado(estadoClienteRepository.findByNombre(cliente.getEstadoNombre()).orElse(null));
    }
  }

  public Cliente buscarPorId(Long id) {
    return clienteRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    clienteRepository.deleteById(id);
  }

  public List<Cliente> buscar(String nombre, String estado, Long vendedorId) {
    return clienteRepository.buscar(
        (nombre != null && !nombre.isBlank()) ? nombre : null,
        (estado != null && !estado.isBlank()) ? estado : null,
        vendedorId);
  }

  public long contarPorEstado(String estado) {
    return contarPorEstado(listarTodos(), estado);
  }

  public long contarPorEstado(List<Cliente> clientes, String estado) {
    return clientes.stream()
        .filter(c -> c.getEstado() != null && estado.equals(c.getEstado().getNombre()))
        .count();
  }
}
