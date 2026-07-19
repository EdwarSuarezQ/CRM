package com.crm.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Cliente;
import com.crm.repository.ClienteRepository;

@Service
public class ClienteService {

  @Autowired
  private ClienteRepository clienteRepository;

  @Autowired
  private VendedorService vendedorService;

  public List<Cliente> listarTodos() {
    return clienteRepository.findAll();
  }

  public Cliente guardar(Cliente cliente) {
    return clienteRepository.save(cliente);
  }

  public Cliente guardar(Cliente cliente, Long vendedorId) {
    cliente.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    return clienteRepository.save(cliente);
  }

  public Cliente guardarConvertido(Cliente cliente, Long vendedorId, Long prospectoOrigenId,
      ProspectoService prospectoService) {
    cliente.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    Cliente guardado = clienteRepository.save(cliente);
    if (prospectoOrigenId != null) {
      prospectoService.eliminar(prospectoOrigenId);
    }
    return guardado;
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
}
