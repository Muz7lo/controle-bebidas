package br.com.senai.controle_bebidas.controller;

import br.com.senai.controle_bebidas.dtos.SetorAtualizacaoDTO;
import br.com.senai.controle_bebidas.dtos.SetorRequestDTO;
import br.com.senai.controle_bebidas.dtos.SetorResponseDTO;
import br.com.senai.controle_bebidas.service.SetorService;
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
@RequestMapping("/api/setores")
public class SetorController {

    private final SetorService setorService;

    public SetorController(SetorService setorService) {
        this.setorService = setorService;
    }

    @PostMapping
    public ResponseEntity<SetorResponseDTO> criar(@RequestBody SetorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(setorService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<SetorResponseDTO>> listar(@RequestParam(required = false) String ativo) {
        return ResponseEntity.ok(setorService.listar(ativo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SetorResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(setorService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SetorResponseDTO> atualizar(@PathVariable Long id,
                                                      @RequestBody SetorAtualizacaoDTO dto) {
        return ResponseEntity.ok(setorService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        setorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
