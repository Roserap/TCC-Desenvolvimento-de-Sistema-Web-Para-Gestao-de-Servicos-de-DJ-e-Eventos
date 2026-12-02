package br.com.portal.sistemadj.controller;

import br.com.portal.sistemadj.model.Equipamento;
import br.com.portal.sistemadj.service.EquipamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/equipamentos")
public class EquipamentoController {

    @Autowired
    private EquipamentoService equipamentoService;

    // UC12 - Cadastrar Equipamento
    @PostMapping
    public ResponseEntity<Equipamento> cadastrar(@RequestBody Equipamento equipamento) {
        Equipamento salvo = equipamentoService.salvarEquipamento(equipamento);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // UC13 - Consultar Equipamento (lista todos)
    @GetMapping
    public ResponseEntity<List<Equipamento>> listar() {
        return ResponseEntity.ok(equipamentoService.listarTodos());
    }

    // UC13 - Consultar Equipamento (por id)
    @GetMapping("/{id}")
    public ResponseEntity<Equipamento> buscarPorId(@PathVariable Long id) {
        return equipamentoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UC14 - Alterar Equipamento
    @PutMapping("/{id}")
    public ResponseEntity<Equipamento> alterar(@PathVariable Long id, @RequestBody Equipamento dados) {
        Equipamento atualizado = equipamentoService.atualizarEquipamento(id, dados);
        return ResponseEntity.ok(atualizado);
    }
}