package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.InsumoAtualizacaoDTO;
import br.com.senai.controle_bebidas.dtos.InsumoRequestDTO;
import br.com.senai.controle_bebidas.dtos.InsumoResponseDTO;
import br.com.senai.controle_bebidas.exception.ApiException;
import br.com.senai.controle_bebidas.model.Fornecedor;
import br.com.senai.controle_bebidas.model.Insumo;
import br.com.senai.controle_bebidas.repository.FornecedorRepository;
import br.com.senai.controle_bebidas.repository.InsumoRepository;
import br.com.senai.controle_bebidas.repository.MovimentacaoRepository;
import br.com.senai.controle_bebidas.util.Validacao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public InsumoService(InsumoRepository insumoRepository,
                         FornecedorRepository fornecedorRepository,
                         MovimentacaoRepository movimentacaoRepository) {
        this.insumoRepository = insumoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public InsumoResponseDTO criar(InsumoRequestDTO dto) {
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        Validacao.objetoObrigatorio(dto.getUnidadeMedida(), "unidadeMedida");
        BigDecimal estoqueMinimo = Validacao.naoNegativo(dto.getEstoqueMinimo(), "estoqueMinimo");
        Validacao.validarEstoqueMinimo(estoqueMinimo, dto.getUnidadeMedida());
        Validacao.objetoObrigatorio(dto.getFornecedorId(), "fornecedorId");

        Fornecedor fornecedor = fornecedorRepository.findById(dto.getFornecedorId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Fornecedor não encontrado"));
        if (!Boolean.TRUE.equals(fornecedor.getAtivo())) {
            throw new ApiException(HttpStatus.CONFLICT, "Fornecedor inativo");
        }

        Insumo insumo = new Insumo();
        insumo.setNome(nome);
        insumo.setUnidadeMedida(dto.getUnidadeMedida());
        insumo.setQuantidadeAtual(BigDecimal.ZERO);
        insumo.setEstoqueMinimo(estoqueMinimo);
        insumo.setFornecedor(fornecedor);
        insumo.setAtivo(true);
        return paraResponse(insumoRepository.save(insumo));
    }

    public List<InsumoResponseDTO> listar(String nome, String ativo) {
        Boolean filtro = Validacao.filtroAtivo(ativo);
        List<Insumo> insumos = filtro == null
                ? insumoRepository.findAllByOrderByNomeAsc()
                : insumoRepository.findByAtivoOrderByNomeAsc(filtro);

        String busca = nome == null ? "" : nome.trim();
        return insumos.stream()
                .filter(i -> busca.isEmpty() || i.getNome().toLowerCase().contains(busca.toLowerCase()))
                .map(this::paraResponse)
                .toList();
    }

    public InsumoResponseDTO buscarPorId(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public InsumoResponseDTO atualizar(Long id, InsumoAtualizacaoDTO dto) {
        Insumo insumo = buscarEntidade(id);
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        Validacao.objetoObrigatorio(dto.getUnidadeMedida(), "unidadeMedida");
        BigDecimal estoqueMinimo = Validacao.naoNegativo(dto.getEstoqueMinimo(), "estoqueMinimo");
        Validacao.validarEstoqueMinimo(estoqueMinimo, dto.getUnidadeMedida());
        Validacao.objetoObrigatorio(dto.getFornecedorId(), "fornecedorId");
        Validacao.objetoObrigatorio(dto.getAtivo(), "ativo");

        if (movimentacaoRepository.existsByInsumoId(id) && dto.getUnidadeMedida() != insumo.getUnidadeMedida()) {
            throw new ApiException(HttpStatus.CONFLICT, "Unidade de medida não pode ser alterada após movimentações");
        }

        Fornecedor fornecedor = fornecedorRepository.findById(dto.getFornecedorId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Fornecedor não encontrado"));
        boolean fornecedorAlterado = !fornecedor.getId().equals(insumo.getFornecedor().getId());
        if (fornecedorAlterado && !Boolean.TRUE.equals(fornecedor.getAtivo())) {
            throw new ApiException(HttpStatus.CONFLICT, "Fornecedor inativo");
        }

        insumo.setNome(nome);
        insumo.setUnidadeMedida(dto.getUnidadeMedida());
        insumo.setEstoqueMinimo(estoqueMinimo);
        insumo.setFornecedor(fornecedor);
        insumo.setAtivo(dto.getAtivo());
        return paraResponse(insumoRepository.save(insumo));
    }

    @Transactional
    public void excluir(Long id) {
        Insumo insumo = buscarEntidade(id);
        if (movimentacaoRepository.existsByInsumoId(id)) {
            // Exclusao logica: preserva o historico de movimentacoes do insumo.
            insumo.setAtivo(false);
            insumoRepository.save(insumo);
        } else {
            insumoRepository.delete(insumo);
        }
    }

    public Insumo buscarEntidade(Long id) {
        return insumoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Insumo não encontrado"));
    }

    private InsumoResponseDTO paraResponse(Insumo insumo) {
        InsumoResponseDTO dto = new InsumoResponseDTO();
        dto.setId(insumo.getId());
        dto.setNome(insumo.getNome());
        dto.setUnidadeMedida(insumo.getUnidadeMedida());
        dto.setQuantidadeAtual(insumo.getQuantidadeAtual());
        dto.setEstoqueMinimo(insumo.getEstoqueMinimo());
        dto.setFornecedorId(insumo.getFornecedor().getId());
        dto.setAtivo(insumo.getAtivo());
        return dto;
    }
}
