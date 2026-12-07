package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.UsuarioAtualizacaoDTO;
import br.com.senai.controle_bebidas.dtos.UsuarioCadastroDTO;
import br.com.senai.controle_bebidas.dtos.UsuarioResponseDTO;
import br.com.senai.controle_bebidas.exception.ApiException;
import br.com.senai.controle_bebidas.model.Usuario;
import br.com.senai.controle_bebidas.repository.UsuarioRepository;
import br.com.senai.controle_bebidas.util.Validacao;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioCadastroDTO dto) {
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        String login = Validacao.textoObrigatorio(dto.getLogin(), "login");
        String senha = Validacao.textoObrigatorio(dto.getSenha(), "senha");

        if (senha.length() < 8) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A senha deve ter no mínimo 8 caracteres");
        }
        if (usuarioRepository.existsByLogin(login)) {
            throw new ApiException(HttpStatus.CONFLICT, "Login já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setLogin(login);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setAtivo(true);

        return paraResponse(usuarioRepository.save(usuario));
    }

    public List<UsuarioResponseDTO> listar(String ativo) {
        Boolean filtro = Validacao.filtroAtivo(ativo);
        List<Usuario> usuarios = filtro == null
                ? usuarioRepository.findAllByOrderByIdAsc()
                : usuarioRepository.findByAtivoOrderByIdAsc(filtro);
        return usuarios.stream().map(this::paraResponse).toList();
    }

    public UsuarioResponseDTO buscarPorId(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioAtualizacaoDTO dto) {
        Usuario usuario = buscarEntidade(id);
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        String login = Validacao.textoObrigatorio(dto.getLogin(), "login");
        Validacao.objetoObrigatorio(dto.getAtivo(), "ativo");

        if (!login.equals(usuario.getLogin()) && usuarioRepository.existsByLogin(login)) {
            throw new ApiException(HttpStatus.CONFLICT, "Login já cadastrado");
        }

        usuario.setNome(nome);
        usuario.setLogin(login);
        usuario.setAtivo(dto.getAtivo());
        return paraResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void inativar(Long id) {
        Usuario usuario = buscarEntidade(id);
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    public Usuario buscarEntidade(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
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
