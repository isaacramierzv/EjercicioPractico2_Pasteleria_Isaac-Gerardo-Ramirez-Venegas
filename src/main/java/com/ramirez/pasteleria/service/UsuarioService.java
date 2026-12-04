package com.ramirez.pasteleria.service;

import com.ramirez.pasteleria.domain.Rol;
import com.ramirez.pasteleria.domain.Usuario;
import com.ramirez.pasteleria.dto.UsuarioEditDTO;
import com.ramirez.pasteleria.dto.UsuarioRegistroDTO;
import java.util.List;

public interface UsuarioService {

    boolean usernameExiste(String username);

    boolean emailExiste(String email);

    void registrar(UsuarioRegistroDTO dto);

    boolean activar(String token);

    List<Usuario> listar();

    List<Rol> listarRoles();

    UsuarioEditDTO obtenerParaEditar(Long id);

    void editar(UsuarioEditDTO dto);

    boolean cambiarEstado(Long id);

    void eliminar(Long id);

    Usuario buscarPorUsername(String username);
}
