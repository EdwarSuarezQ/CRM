package com.crm.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Vendedor;
import com.crm.repository.VendedorRepository;

@Service
public class VendedorService {

  @Autowired
  private VendedorRepository vendedorRepository;

  public List<Vendedor> listarTodos() {
    return vendedorRepository.findAll();
  }

  public Vendedor guardar(Vendedor vendedor) {
    return vendedorRepository.save(vendedor);
  }

  public Vendedor buscarPorId(Long id) {
    return vendedorRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    vendedorRepository.deleteById(id);
  }

  public List<Vendedor> buscar(String nombre, String estado) {
    return vendedorRepository.buscar(
        (nombre != null && !nombre.isBlank()) ? nombre : null,
        (estado != null && !estado.isBlank()) ? estado : null);
  }
}
