package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.FornecedorAtualizacaoDTO;
import br.com.senai.controle_bebidas.dtos.FornecedorRequestDTO;
import br.com.senai.controle_bebidas.dtos.FornecedorResponseDTO;
import br.com.senai.controle_bebidas.exception.ApiException;
import br.com.senai.controle_bebidas.model.Fornecedor;
import br.com.senai.controle_bebidas.repository.FornecedorRepository;
import br.com.senai.controle_bebidas.repository.InsumoRepository;
import br.com.senai.controle_bebidas.util.Validacao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final InsumoRepository insumoRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository, InsumoRepository insumoRepository) {
        this.fornecedorRepository = fornecedorRepository;
        this.insumoRepository = insumoRepository;
    }

    @Transactional
    public FornecedorResponseDTO criar(FornecedorRequestDTO dto) {
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        String cnpj = Validacao.cnpj(dto.getCnpj());

        if (fornecedorRepository.existsByCnpj(cnpj)) {
            throw new ApiException(HttpStatus.CONFLICT, "CNPJ já cadastrado");
        }

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(nome);
        fornecedor.setCnpj(cnpj);
        fornecedor.setTelefone(dto.getTelefone());
        fornecedor.setAtivo(true);
        return paraResponse(fornecedorRepository.save(fornecedor));
    }

    public List<FornecedorResponseDTO> listar(String ativo) {
        Boolean filtro = Validacao.filtroAtivo(ativo);
        List<Fornecedor> fornecedores = filtro == null
                ? fornecedorRepository.findAllByOrderByIdAsc()
                : fornecedorRepository.findByAtivoOrderByIdAsc(filtro);
        return fornecedores.stream().map(this::paraResponse).toList();
    }

    public FornecedorResponseDTO buscarPorId(Long id) {
        return paraResponse(buscarEntidade(id));
    }

    @Transactional
    public FornecedorResponseDTO atualizar(Long id, FornecedorAtualizacaoDTO dto) {
        Fornecedor fornecedor = buscarEntidade(id);
        String nome = Validacao.textoObrigatorio(dto.getNome(), "nome");
        String cnpj = Validacao.cnpj(dto.getCnpj());
        Validacao.objetoObrigatorio(dto.getAtivo(), "ativo");

        if (fornecedorRepository.existsByCnpjAndIdNot(cnpj, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "CNPJ já cadastrado");
        }

        fornecedor.setNome(nome);
        fornecedor.setCnpj(cnpj);
        fornecedor.setTelefone(dto.getTelefone());
        fornecedor.setAtivo(dto.getAtivo());
        return paraResponse(fornecedorRepository.save(fornecedor));
    }

    @Transactional
    public void excluir(Long id) {
        Fornecedor fornecedor = buscarEntidade(id);
        if (insumoRepository.existsByFornecedorId(id)) {
            // Exclusao logica: preserva a referencia dos insumos vinculados.
            fornecedor.setAtivo(false);
            fornecedorRepository.save(fornecedor);
        } else {
            fornecedorRepository.delete(fornecedor);
        }
    }

    public Fornecedor buscarEntidade(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Fornecedor não encontrado"));
    }

    private FornecedorResponseDTO paraResponse(Fornecedor fornecedor) {
        FornecedorResponseDTO dto = new FornecedorResponseDTO();
        dto.setId(fornecedor.getId());
        dto.setNome(fornecedor.getNome());
        dto.setCnpj(fornecedor.getCnpj());
        dto.setTelefone(fornecedor.getTelefone());
        dto.setAtivo(fornecedor.getAtivo());
        return dto;
    }
}
