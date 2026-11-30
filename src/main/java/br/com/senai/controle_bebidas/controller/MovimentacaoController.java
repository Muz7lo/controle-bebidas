package br.com.senai.controle_bebidas.controller;

import br.com.senai.controle_bebidas.dtos.MovimentacaoFiltroDTO;
import br.com.senai.controle_bebidas.dtos.MovimentacaoRequestDTO;
import br.com.senai.controle_bebidas.dtos.MovimentacaoResponseDTO;
import br.com.senai.controle_bebidas.model.Usuario;
import br.com.senai.controle_bebidas.service.MovimentacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;

    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponseDTO> registrar(@RequestBody MovimentacaoRequestDTO dto,
                                                             @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimentacaoService.registrar(dto, usuario));
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoResponseDTO>> listar(@ModelAttribute MovimentacaoFiltroDTO filtro) {
        return ResponseEntity.ok(movimentacaoService.listar(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(movimentacaoService.buscarPorId(id));
    }
}
