package br.com.portal.sistemadj.controller;
import java.time.LocalDate;
import br.com.portal.sistemadj.model.Evento;
import br.com.portal.sistemadj.model.StatusEvento;
import java.util.List;
import br.com.portal.sistemadj.service.EventoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    @Autowired
    private EventoService eventoService;

    // UC05 - Cadastrar Evento (aplica RN08/RN09 dentro do Service)
    @PostMapping
    public ResponseEntity<Evento> cadastrar(@RequestBody Evento evento) {
        Evento eventoSalvo = eventoService.agendarEvento(evento);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoSalvo);
    }
    // UC09/UC18 - Consultar Evento / Consultar Agenda (filtro por periodo opcional)
    @GetMapping
    public ResponseEntity<List<Evento>> listar(
            @RequestParam(required = false) LocalDate dataInicio,
            @RequestParam(required = false) LocalDate dataFim) {
        return ResponseEntity.ok(eventoService.consultarAgenda(dataInicio, dataFim));
    }
    

    // UC09 - Consultar Evento (por id)
    @GetMapping("/{id}")
    public ResponseEntity<Evento> buscarPorId(@PathVariable Long id) {
        return eventoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UC08 - Alterar Evento
    @PutMapping("/{id}")
    public ResponseEntity<Evento> alterar(@PathVariable Long id, @RequestBody Evento dados) {
        Evento atualizado = eventoService.atualizarEvento(id, dados);
        return ResponseEntity.ok(atualizado);
    }

    // UC10 - Alterar Situacao do Evento
    @PatchMapping("/{id}/situacao")
    public ResponseEntity<Evento> alterarSituacao(@PathVariable Long id, @RequestParam StatusEvento novaSituacao) {
        Evento atualizado = eventoService.alterarSituacao(id, novaSituacao);
        return ResponseEntity.ok(atualizado);
    }
}