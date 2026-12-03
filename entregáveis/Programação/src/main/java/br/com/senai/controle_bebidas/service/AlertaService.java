package br.com.senai.controle_bebidas.service;

import br.com.senai.controle_bebidas.dtos.AlertaResponseDTO;
import br.com.senai.controle_bebidas.enums.SituacaoAlerta;
import br.com.senai.controle_bebidas.model.Insumo;
import br.com.senai.controle_bebidas.repository.InsumoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertaService {

    private final InsumoRepository insumoRepository;

    public AlertaService(InsumoRepository insumoRepository) {
        this.insumoRepository = insumoRepository;
    }

    public List<AlertaResponseDTO> listarEstoqueCritico() {
        return insumoRepository.buscarInsumosComEstoqueCritico()
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    private AlertaResponseDTO paraResponse(Insumo insumo) {
        AlertaResponseDTO dto = new AlertaResponseDTO();
        dto.setInsumoId(insumo.getId());
        dto.setNome(insumo.getNome());
        dto.setQuantidadeAtual(insumo.getQuantidadeAtual());
        dto.setEstoqueMinimo(insumo.getEstoqueMinimo());
        dto.setSituacao(SituacaoAlerta.CRITICO);
        return dto;
    }
}
