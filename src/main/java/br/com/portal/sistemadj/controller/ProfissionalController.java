package br.com.portal.sistemadj.controller;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import br.com.portal.sistemadj.security.SessaoUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;
import br.com.portal.sistemadj.dto.LoginRequestDTO;
import br.com.portal.sistemadj.dto.ProfissionalResponseDTO;
import br.com.portal.sistemadj.model.Profissional;
import br.com.portal.sistemadj.model.StatusProfissional;
import br.com.portal.sistemadj.service.ProfissionalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profissionais")
public class ProfissionalController {

    @Autowired
    private ProfissionalService profissionalService;

    // UC26 - Autocadastrar Profissional
    @PostMapping
    public ResponseEntity<ProfissionalResponseDTO> autocadastrar(@RequestBody Profissional profissional) {
        Profissional salvo = profissionalService.autocadastrar(profissional);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ProfissionalResponseDTO(salvo));
    }

    // UC01 - Autenticar Usuario (parte Profissional)
    @PostMapping("/login")
    public ResponseEntity<ProfissionalResponseDTO> login(@RequestBody LoginRequestDTO loginRequest, HttpServletRequest request) {
        Profissional autenticado = profissionalService.autenticar(loginRequest.getEmail(), loginRequest.getSenha());
        SessaoUtil.autenticarNaSessao(request, autenticado.getEmail(), "PROFISSIONAL");
        return ResponseEntity.ok(new ProfissionalResponseDTO(autenticado));
    }
    
    // UC25 - Aprovar/Bloquear/Reativar Profissional
    @PatchMapping("/{id}/situacao")
    public ResponseEntity<ProfissionalResponseDTO> alterarSituacao(
            @PathVariable Long id,
            @RequestParam StatusProfissional novaSituacao) {
        Profissional atualizado = profissionalService.alterarSituacao(id, novaSituacao);
        return ResponseEntity.ok(new ProfissionalResponseDTO(atualizado));
    }
    // UC22 - Cadastrar Profissional (pelo Administrador)
    @PostMapping("/cadastro-admin")
    public ResponseEntity<ProfissionalResponseDTO> cadastrarPorAdmin(@RequestBody Profissional profissional) {
        Profissional salvo = profissionalService.cadastrarPorAdmin(profissional);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ProfissionalResponseDTO(salvo));
    }

    // UC23 - Consultar Profissional (lista todos)
    @GetMapping
    public ResponseEntity<List<ProfissionalResponseDTO>> listar() {
        List<ProfissionalResponseDTO> lista = profissionalService.listarTodos().stream()
                .map(ProfissionalResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    // UC23 - Consultar Profissional (por id)
    @GetMapping("/{id}")
    public ResponseEntity<ProfissionalResponseDTO> buscarPorId(@PathVariable Long id) {
        return profissionalService.buscarPorId(id)
                .map(p -> ResponseEntity.ok(new ProfissionalResponseDTO(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    // UC24 - Alterar Profissional
    @PutMapping("/{id}")
    public ResponseEntity<ProfissionalResponseDTO> alterar(@PathVariable Long id, @RequestBody Profissional dados) {
        Profissional atualizado = profissionalService.atualizarProfissional(id, dados);
        return ResponseEntity.ok(new ProfissionalResponseDTO(atualizado));
    }
    
    // UC-novo - Solicitar recuperacao de senha
    @PostMapping("/recuperar-senha")
    public ResponseEntity<Map<String, String>> solicitarRecuperacaoSenha(@RequestBody Map<String, String> corpo) {
        String token = profissionalService.solicitarRecuperacaoSenha(corpo.get("email"));
        Map<String, String> resposta = new HashMap<>();
        resposta.put("token", token);
        return ResponseEntity.ok(resposta);
    }

    // UC-novo - Redefinir senha
    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinirSenha(@RequestBody Map<String, String> corpo) {
        profissionalService.redefinirSenha(corpo.get("email"), corpo.get("token"), corpo.get("novaSenha"));
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        profissionalService.excluirProfissional(id);
        return ResponseEntity.noContent().build();
    }
}