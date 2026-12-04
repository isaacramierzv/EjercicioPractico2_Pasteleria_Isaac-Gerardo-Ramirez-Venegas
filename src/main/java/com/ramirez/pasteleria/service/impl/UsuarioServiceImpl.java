package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.domain.Rol;
import com.ramirez.pasteleria.domain.Usuario;
import com.ramirez.pasteleria.dto.UsuarioEditDTO;
import com.ramirez.pasteleria.dto.UsuarioRegistroDTO;
import com.ramirez.pasteleria.repository.RolRepository;
import com.ramirez.pasteleria.repository.UsuarioRepository;
import com.ramirez.pasteleria.service.EmailService;
import com.ramirez.pasteleria.service.UsuarioService;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              RolRepository rolRepository,
                              PasswordEncoder passwordEncoder,
                              EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // ---------- Registro y activación ----------

    @Override
    public boolean usernameExiste(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    @Override
    public boolean emailExiste(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public void registrar(UsuarioRegistroDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setUsername(dto.getUsername());
        usuario.setNombre(dto.getNombre());
        usuario.setApellidos(dto.getApellidos());
        usuario.setEmail(dto.getEmail());
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setActivo(false);
        usuario.setTokenActivacion(UUID.randomUUID().toString());

        // En la tabla rol el nombre es "CLIENTE" (el prefijo ROLE_ se agrega al autenticar)
        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException("No existe el rol CLIENTE"));
        usuario.getRoles().add(rolCliente);

        usuarioRepository.save(usuario);
        // Si el correo falla se lanza excepción y se revierte el registro
        emailService.enviarActivacion(usuario.getEmail(), usuario.getUsername(), usuario.getTokenActivacion());
    }

    @Override
    @Transactional
    public boolean activar(String token) {
        return usuarioRepository.findByTokenActivacion(token)
                .map(usuario -> {
                    usuario.setActivo(true);
                    usuario.setTokenActivacion(null);
                    usuarioRepository.save(usuario);
                    return true;
                })
                .orElse(false);
    }

    // ---------- CRUD para ADMIN ----------

    @Override
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Override
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    @Override
    public UsuarioEditDTO obtenerParaEditar(Long id) {
        Usuario usuario = buscarPorId(id);
        UsuarioEditDTO dto = new UsuarioEditDTO();
        dto.setId(usuario.getId());
        dto.setUsername(usuario.getUsername());
        dto.setNombre(usuario.getNombre());
        dto.setApellidos(usuario.getApellidos());
        dto.setEmail(usuario.getEmail());
        dto.setActivo(usuario.isActivo());
        usuario.getRoles().forEach(rol -> dto.getRolIds().add(rol.getId()));
        return dto;
    }

    @Override
    @Transactional
    public void editar(UsuarioEditDTO dto) {
        Usuario usuario = buscarPorId(dto.getId());
        usuario.setUsername(dto.getUsername());
        usuario.setNombre(dto.getNombre());
        usuario.setApellidos(dto.getApellidos());
        usuario.setEmail(dto.getEmail());
        usuario.setActivo(dto.isActivo());
        usuario.setRoles(new HashSet<>(rolRepository.findAllById(dto.getRolIds())));
        usuarioRepository.saveAndFlush(usuario);
    }

    @Override
    @Transactional
    public boolean cambiarEstado(Long id) {
        Usuario usuario = buscarPorId(id);
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
        return usuario.isActivo();
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
        usuarioRepository.flush(); // fuerza el error de llave foránea aquí (usuario con pedidos)
    }

    @Override
    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username).orElse(null);
    }

    private Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }
}
