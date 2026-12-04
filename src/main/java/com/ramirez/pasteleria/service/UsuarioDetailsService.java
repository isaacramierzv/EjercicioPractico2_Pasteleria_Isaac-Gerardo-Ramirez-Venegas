/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.service;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.domain.Usuario;
import com.ramirez.pasteleria.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        List<GrantedAuthority> authorities = u.getRoles().stream()
                .map(r -> r.getNombre())
                .map(n -> n.startsWith("ROLE_") ? n : "ROLE_" + n)
                .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                .toList();

        return User.builder()
                .username(u.getUsername())
                .password(u.getPassword())
                .disabled(!u.isActivo()) // inactivo = no puede iniciar sesión
                .authorities(authorities)
                .build();
    }
}