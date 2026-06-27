package com.crm.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.crm.entity.Usuario;
import com.crm.repository.UsuarioRepository;

@Service
public class UsuarioService {

  @Autowired
  private UsuarioRepository usuarioRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  public List<Usuario> listarTodos() {
    return usuarioRepository.findAll();
  }

  public Usuario guardar(Usuario usuario) {
    if (usuario.getId() == null) {
      if (usuario.getPassword() != null && !usuario.getPassword().isBlank() && !esPasswordCodificada(usuario.getPassword())) {
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
      }
    } else {
      Usuario existente = usuarioRepository.findById(usuario.getId()).orElse(null);
      if (existente != null) {
        existente.setUsername(usuario.getUsername());
        existente.setRol(usuario.getRol());
        existente.setVendedor(usuario.getVendedor());
        if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
          if (esPasswordCodificada(usuario.getPassword())) {
            existente.setPassword(usuario.getPassword());
          } else {
            existente.setPassword(passwordEncoder.encode(usuario.getPassword()));
          }
        }
        return usuarioRepository.save(existente);
      }
    }
    return usuarioRepository.save(usuario);
  }

  public Usuario buscarPorId(Long id) {
    return usuarioRepository.findById(id).orElse(null);
  }

  public Usuario buscarPorUsername(String username) {
    return usuarioRepository.findByUsername(username);
  }

  public void eliminar(Long id) {
    usuarioRepository.deleteById(id);
  }

  private boolean esPasswordCodificada(String password) {
    return password != null && password.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$");
  }
}
