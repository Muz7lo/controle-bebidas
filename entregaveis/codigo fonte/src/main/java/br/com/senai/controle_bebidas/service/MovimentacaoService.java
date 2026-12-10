package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.MovimentacaoFiltroDTO;
import br.com.senai.controle_bebidas.dtos.MovimentacaoRequestDTO;
import br.com.senai.controle_bebidas.dtos.MovimentacaoResponseDTO;
import br.com.senai.controle_bebidas.enums.TipoMovimentacao;
import br.com.senai.controle_bebidas.exception.ApiException;
import br.com.senai.controle_bebidas.model.Insumo;
import br.com.senai.controle_bebidas.model.Movimentacao;
import br.com.senai.controle_bebidas.model.Setor;
import br.com.senai.controle_bebidas.model.Usuario;
import br.com.senai.controle_bebidas.repository.InsumoRepository;
import br.com.senai.controle_bebidas.repository.MovimentacaoRepository;
import br.com.senai.controle_bebidas.repository.SetorRepository;
import br.com.senai.controle_bebidas.repository.UsuarioRepository;
import br.com.senai.controle_bebidas.util.Validacao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final InsumoRepository insumoRepository;
    private final SetorRepository setorRepository;
    private final UsuarioRepository usuarioRepository;

    public MovimentacaoService(MovimentacaoRepository movimentacaoRepository,
                               InsumoRepository insumoRepository,
                               SetorRepository setorRepository,
                               UsuarioRepository usuarioRepository) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.insumoRepository = insumoRepository;
        this.setorRepository = setorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public MovimentacaoResponseDTO registrar(MovimentacaoRequestDTO dto) {
        Validacao.objetoObrigatorio(dto.getInsumoId(), "insumoId");
        Validacao.objetoObrigatorio(dto.getTipo(), "tipo");
        Validacao.objetoObrigatorio(dto.getQuantidade(), "quantidade");
        Validacao.objetoObrigatorio(dto.getUsuarioId(), "usuarioId");
        Validacao.objetoObrigatorio(dto.getDataMovimentacao(), "dataMovimentacao");

        if (dto.getDataMovimentacao().isAfter(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A data da movimentação não pode ser futura");
        }

        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ApiException(HttpStatus.CONFLICT, "Usuário inativo");
        }

        Insumo insumo = insumoRepository.findByIdForUpdate(dto.getInsumoId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Insumo não encontrado"));

        if (!Boolean.TRUE.equals(insumo.getAtivo())) {
            throw new ApiException(HttpStatus.CONFLICT, "Insumo inativo");
        }

        Validacao.validarQuantidade(dto.getQuantidade(), insumo.getUnidadeMedida());

        Setor setor = null;
        if (dto.getTipo() == TipoMovimentacao.SAIDA) {
            if (dto.getSetorId() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "O campo setorId é obrigatório para saída");
            }
            if (dto.getLote() != null || dto.getValidade() != null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Saída não permite lote ou validade");
            }
            setor = setorRepository.findById(dto.getSetorId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Setor não encontrado"));
            if (!Boolean.TRUE.equals(setor.getAtivo())) {
                throw new ApiException(HttpStatus.CONFLICT, "Setor inativo");
            }
        } else {
            if (dto.getValidade() != null && dto.getValidade().isBefore(dto.getDataMovimentacao())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "A validade não pode ser anterior à data da movimentação");
            }
        }

        BigDecimal saldoAnterior = insumo.getQuantidadeAtual();
        BigDecimal saldoAtual = dto.getTipo() == TipoMovimentacao.ENTRADA
                ? saldoAnterior.add(dto.getQuantidade())
                : saldoAnterior.subtract(dto.getQuantidade());

        if (saldoAtual.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Quantidade solicitada superior ao estoque disponível");
        }

        insumo.setQuantidadeAtual(saldoAtual);
        insumoRepository.save(insumo);

        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setInsumo(insumo);
        movimentacao.setTipo(dto.getTipo());
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setSetor(setor);
        movimentacao.setUsuario(usuario);
        movimentacao.setDataMovimentacao(dto.getDataMovimentacao());
        movimentacao.setDataRegistro(OffsetDateTime.now());
        movimentacao.setLote(dto.getLote());
        movimentacao.setValidade(dto.getValidade());
        movimentacao.setSaldoAnterior(saldoAnterior);
        movimentacao.setSaldoAtual(saldoAtual);

        return paraResponse(movimentacaoRepository.save(movimentacao));
    }

    public List<MovimentacaoResponseDTO> listar(MovimentacaoFiltroDTO filtro) {
        if (filtro.getDataInicio() != null && filtro.getDataFim() != null
                && filtro.getDataInicio().isAfter(filtro.getDataFim())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "A data de início não pode ser posterior à data de fim");
        }

        return movimentacaoRepository.findByFiltros(
                        filtro.getInsumoId(),
                        filtro.getSetorId(),
                        filtro.getUsuarioId(),
                        filtro.getTipo(),
                        filtro.getDataInicio(),
                        filtro.getDataFim())
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    public MovimentacaoResponseDTO buscarPorId(Long id) {
        Movimentacao movimentacao = movimentacaoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Movimentação não encontrada"));
        return paraResponse(movimentacao);
    }

    private MovimentacaoResponseDTO paraResponse(Movimentacao movimentacao) {
        MovimentacaoResponseDTO dto = new MovimentacaoResponseDTO();
        dto.setId(movimentacao.getId());
        dto.setInsumoId(movimentacao.getInsumo().getId());
        dto.setTipo(movimentacao.getTipo());
        dto.setQuantidade(movimentacao.getQuantidade());
        dto.setSetorId(movimentacao.getSetor() == null ? null : movimentacao.getSetor().getId());
        dto.setUsuarioId(movimentacao.getUsuario().getId());
        dto.setDataMovimentacao(movimentacao.getDataMovimentacao());
        dto.setDataRegistro(movimentacao.getDataRegistro());
        dto.setLote(movimentacao.getLote());
        dto.setValidade(movimentacao.getValidade());
        dto.setSaldoAnterior(movimentacao.getSaldoAnterior());
        dto.setSaldoAtual(movimentacao.getSaldoAtual());
        return dto;
    }
}
