package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.LoginRequestDTO;
import br.com.senai.controle_bebidas.dtos.TokenResponseDTO;
import br.com.senai.controle_bebidas.exception.ApiException;
import br.com.senai.controle_bebidas.model.Usuario;
import br.com.senai.controle_bebidas.repository.UsuarioRepository;
import br.com.senai.controle_bebidas.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public TokenResponseDTO login(LoginRequestDTO dto) {
        String login = dto.getLogin() == null ? "" : dto.getLogin().trim();
        String senha = dto.getSenha() == null ? "" : dto.getSenha();

        Usuario usuario = usuarioRepository.findByLogin(login).orElse(null);
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())
                || !passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        TokenResponseDTO resposta = new TokenResponseDTO();
        resposta.setToken(jwtService.gerarToken(usuario));
        resposta.setTipo("Bearer");
        resposta.setExpiraEm(jwtService.getExpiration());
        return resposta;
    }
}
