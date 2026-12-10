package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.LoginRequestDTO;
import br.com.senai.controle_bebidas.dtos.UsuarioResponseDTO;
import br.com.senai.controle_bebidas.exception.ApiException;
import br.com.senai.controle_bebidas.model.Usuario;
import br.com.senai.controle_bebidas.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponseDTO login(LoginRequestDTO dto) {
        String login = dto.getLogin() == null ? "" : dto.getLogin().trim();
        String senha = dto.getSenha() == null ? "" : dto.getSenha();

        Usuario usuario = usuarioRepository.findByLogin(login).orElse(null);
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())
                || !passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        return paraResponse(usuario);
    }

    private UsuarioResponseDTO paraResponse(Usuario usuario) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setLogin(usuario.getLogin());
        dto.setAtivo(usuario.getAtivo());
        return dto;
    }
}
