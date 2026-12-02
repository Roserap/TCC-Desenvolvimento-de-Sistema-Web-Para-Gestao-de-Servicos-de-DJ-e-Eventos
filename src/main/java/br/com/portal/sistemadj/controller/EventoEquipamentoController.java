package br.com.portal.sistemadj.controller;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import br.com.portal.sistemadj.model.EventoEquipamento;
import br.com.portal.sistemadj.service.EventoEquipamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evento-equipamentos")
public class EventoEquipamentoController {

    @Autowired
    private EventoEquipamentoService eventoEquipamentoService;

    // UC15 - Associar Equipamento ao Evento (aplica RN11, RN12, RN13, RN19 no Service)
    @PostMapping
    public ResponseEntity<EventoEquipamento> associar(@RequestBody EventoEquipamento eventoEquipamento) {
        EventoEquipamento salvo = eventoEquipamentoService.associarEquipamentoAoEvento(eventoEquipamento);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }
    // UC16 - Verificar Disponibilidade (um equipamento, periodo obrigatorio)
    @GetMapping("/disponibilidade/{idEquipamento}")
    public ResponseEntity<Map<String, Object>> verificarDisponibilidade(
            @PathVariable Long idEquipamento,
            @RequestParam LocalDate data,
            @RequestParam LocalTime horaInicio,
            @RequestParam LocalTime horaFim) {
        return ResponseEntity.ok(
                eventoEquipamentoService.verificarDisponibilidade(idEquipamento, data, horaInicio, horaFim));
    }

    // UC17 - Consultar Disponibilidade (todos os equipamentos, periodo opcional)
    @GetMapping("/disponibilidade")
    public ResponseEntity<List<Map<String, Object>>> consultarDisponibilidadeGeral(
            @RequestParam LocalDate data,
            @RequestParam(required = false) LocalTime horaInicio,
            @RequestParam(required = false) LocalTime horaFim) {
        // Se nao informar horario, considera o dia inteiro (00:00 as 23:59:59)
        LocalTime inicio = (horaInicio != null) ? horaInicio : LocalTime.MIN;
        LocalTime fim = (horaFim != null) ? horaFim : LocalTime.MAX;
        return ResponseEntity.ok(eventoEquipamentoService.consultarDisponibilidadeGeral(data, inicio, fim));
        
    }

    @GetMapping("/evento/{idEvento}")
    public ResponseEntity<List<EventoEquipamento>> listarPorEvento(@PathVariable Long idEvento) {
        return ResponseEntity.ok(eventoEquipamentoService.listarPorEvento(idEvento));
    }
}