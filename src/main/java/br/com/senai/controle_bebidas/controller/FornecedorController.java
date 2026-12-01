package br.com.senai.controle_bebidas.controller;

import br.com.senai.controle_bebidas.dtos.FornecedorAtualizacaoDTO;
import br.com.senai.controle_bebidas.dtos.FornecedorRequestDTO;
import br.com.senai.controle_bebidas.dtos.FornecedorResponseDTO;
import br.com.senai.controle_bebidas.service.FornecedorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedorService;

    public FornecedorController(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    @PostMapping
    public ResponseEntity<FornecedorResponseDTO> criar(@RequestBody FornecedorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fornecedorService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<FornecedorResponseDTO>> listar(@RequestParam(required = false) String ativo) {
        return ResponseEntity.ok(fornecedorService.listar(ativo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FornecedorResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(fornecedorService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FornecedorResponseDTO> atualizar(@PathVariable Long id,
                                                           @RequestBody FornecedorAtualizacaoDTO dto) {
        return ResponseEntity.ok(fornecedorService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        fornecedorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
