package com.crm.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Cliente;
import com.crm.repository.ClienteRepository;

@Service
public class ClienteService {

  @Autowired
  private ClienteRepository clienteRepository;

  public List<Cliente> listarTodos() {
    return clienteRepository.findAll();
  }

  public Cliente guardar(Cliente cliente) {
    return clienteRepository.save(cliente);
  }

  public Cliente buscarPorId(Long id) {
    return clienteRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    clienteRepository.deleteById(id);
  }

  public List<Cliente> buscarPorNombre(String nombre) {
    if (nombre == null || nombre.isBlank()) return listarTodos();
    String termino = "%" + nombre.toLowerCase() + "%";
    List<Cliente> todos = listarTodos();
    List<Cliente> resultado = new ArrayList<>();
    for (Cliente c : todos) {
      if (c.getNombre() != null && c.getNombre().toLowerCase().contains(nombre.toLowerCase())) {
        resultado.add(c);
      }
    }
    return resultado;
  }

  public List<Cliente> buscarPorEstado(String estado) {
    if (estado == null || estado.isBlank()) return listarTodos();
    List<Cliente> todos = listarTodos();
    List<Cliente> resultado = new ArrayList<>();
    for (Cliente c : todos) {
      if (estado.equals(c.getEstado())) {
        resultado.add(c);
      }
    }
    return resultado;
  }

  public List<Cliente> buscarPorVendedor(Long vendedorId) {
    if (vendedorId == null) return listarTodos();
    List<Cliente> todos = listarTodos();
    List<Cliente> resultado = new ArrayList<>();
    for (Cliente c : todos) {
      if (c.getVendedor() != null && c.getVendedor().getId().equals(vendedorId)) {
        resultado.add(c);
      }
    }
    return resultado;
  }
}
