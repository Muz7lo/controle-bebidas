package br.com.senai.controle_bebidas.controller;

import br.com.senai.controle_bebidas.dtos.InsumoAtualizacaoDTO;
import br.com.senai.controle_bebidas.dtos.InsumoRequestDTO;
import br.com.senai.controle_bebidas.dtos.InsumoResponseDTO;
import br.com.senai.controle_bebidas.service.InsumoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/insumos")
public class InsumoController {

    private final InsumoService insumoService;

    public InsumoController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }

    @PostMapping
    public ResponseEntity<InsumoResponseDTO> criar(@RequestBody InsumoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(insumoService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<InsumoResponseDTO>> listar(@RequestParam(required = false) String nome,
                                                          @RequestParam(required = false) String ativo) {
        return ResponseEntity.ok(insumoService.listar(nome, ativo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InsumoResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(insumoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InsumoResponseDTO> atualizar(@PathVariable Long id,
                                                       @RequestBody InsumoAtualizacaoDTO dto) {
        return ResponseEntity.ok(insumoService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        insumoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
