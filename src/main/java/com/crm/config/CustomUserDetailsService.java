package com.crm.config;

import com.crm.entity.Usuario;
import com.crm.repository.UsuarioRepository;
import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  @Autowired
  private UsuarioRepository usuarioRepository;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    Usuario usuario = usuarioRepository.findByUsername(username);

    if (usuario == null) {
      throw new UsernameNotFoundException("Usuario no encontrado");
    }

    Collection<GrantedAuthority> authorities = List.of(
      new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre())
    );

    return new org.springframework.security.core.userdetails.User(
      usuario.getUsername(),
      usuario.getPassword(),
      authorities
    );
  }
}
