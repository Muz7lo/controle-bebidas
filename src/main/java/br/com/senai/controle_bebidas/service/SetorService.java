package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.SetorAtualizacaoDTO;
import br.com.senai.controle_bebidas.dtos.SetorRequestDTO;
import br.com.senai.controle_bebidas.dtos.SetorResponseDTO;
import br.com.senai.controle_bebidas.exception.ApiException;
import br.com.senai.controle_bebidas.model.Setor;
import br.com.senai.controle_bebidas.repository.MovimentacaoRepository;
import br.com.senai.controle_bebidas.repository.SetorRepository;
import br.com.senai.controle_bebidas.util.Validacao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SetorService {

    private final SetorRepository setorRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public SetorService(SetorRepository setorRepository, MovimentacaoRepository movimentacaoRepository) {
        this.setorRepository = setorRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public SetorResponseDTO criar(SetorRequestDTO dto) {
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        if (setorRepository.existsByNomeAndAtivoTrue(nome)) {
            throw new ApiException(HttpStatus.CONFLICT, "Nome de setor já cadastrado");
        }

        Setor setor = new Setor();
        setor.setNome(nome);
        setor.setDescricao(dto.getDescricao());
        setor.setAtivo(true);
        return paraResponse(setorRepository.save(setor));
    }

    public List<SetorResponseDTO> listar(String ativo) {
        Boolean filtro = Validacao.filtroAtivo(ativo);
        List<Setor> setores = filtro == null
                ? setorRepository.findAllByOrderByIdAsc()
                : setorRepository.findByAtivoOrderByIdAsc(filtro);
        return setores.stream().map(this::paraResponse).toList();
    }

    public SetorResponseDTO buscarPorId(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public SetorResponseDTO atualizar(Long id, SetorAtualizacaoDTO dto) {
        Setor setor = buscarEntidade(id);
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        Validacao.objetoObrigatorio(dto.getAtivo(), "ativo");

        if (setorRepository.existsByNomeAndAtivoTrueAndIdNot(nome, id) && Boolean.TRUE.equals(dto.getAtivo())) {
            throw new ApiException(HttpStatus.CONFLICT, "Nome de setor já cadastrado");
        }

        setor.setNome(nome);
        setor.setDescricao(dto.getDescricao());
        setor.setAtivo(dto.getAtivo());
        return paraResponse(setorRepository.save(setor));
    }

    @Transactional
    public void excluir(Long id) {
        Setor setor = buscarEntidade(id);
        if (movimentacaoRepository.existsBySetorId(id)) {
            // Exclusao logica: preserva o historico de movimentacoes do setor.
            setor.setAtivo(false);
            setorRepository.save(setor);
        } else {
            setorRepository.delete(setor);
        }
    }

    public Setor buscarEntidade(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Setor não encontrado"));
    }

    private SetorResponseDTO paraResponse(Setor setor) {
        SetorResponseDTO dto = new SetorResponseDTO();
        dto.setId(setor.getId());
        dto.setNome(setor.getNome());
        dto.setDescricao(setor.getDescricao());
        dto.setAtivo(setor.getAtivo());
        return dto;
    }
}
