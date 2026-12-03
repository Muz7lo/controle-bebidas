package br.com.senai.controle_bebidas.controller;

import br.com.senai.controle_bebidas.dtos.AlertaResponseDTO;
import br.com.senai.controle_bebidas.service.AlertaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping("/estoque")
    public ResponseEntity<List<AlertaResponseDTO>> listarEstoque() {
        return ResponseEntity.ok(alertaService.listarEstoqueCritico());
    }
}
