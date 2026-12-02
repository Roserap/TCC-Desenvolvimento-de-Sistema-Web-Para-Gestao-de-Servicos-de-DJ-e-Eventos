package br.com.portal.sistemadj.controller;
import br.com.portal.sistemadj.security.SessaoUtil;
import java.util.Map;
import java.util.HashMap;
import jakarta.servlet.http.HttpServletRequest;

import br.com.portal.sistemadj.dto.AdministradorResponseDTO;
import br.com.portal.sistemadj.dto.LoginRequestDTO;
import br.com.portal.sistemadj.model.Administrador;
import br.com.portal.sistemadj.repository.AdministradorRepository;
import br.com.portal.sistemadj.service.AdministradorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/administradores")
public class AdministradorController {

    @Autowired
    private AdministradorService administradorService;

    @Autowired
    private AdministradorRepository administradorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // UC01 - Autenticar Usuario (parte Administrador)
    @PostMapping("/login")
    public ResponseEntity<AdministradorResponseDTO> login(@RequestBody LoginRequestDTO loginRequest, HttpServletRequest request) {
        Administrador autenticado = administradorService.autenticar(loginRequest.getEmail(), loginRequest.getSenha());
        SessaoUtil.autenticarNaSessao(request, autenticado.getEmail(), "ADMINISTRADOR");
        return ResponseEntity.ok(new AdministradorResponseDTO(autenticado));
    }
    
    // UC-novo - Solicitar recuperacao de senha
    @PostMapping("/recuperar-senha")
    public ResponseEntity<Map<String, String>> solicitarRecuperacaoSenha(@RequestBody Map<String, String> corpo) {
        String token = administradorService.solicitarRecuperacaoSenha(corpo.get("email"));
        Map<String, String> resposta = new HashMap<>();
        resposta.put("token", token);
        return ResponseEntity.ok(resposta);
    }

    // UC-novo - Redefinir senha
    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinirSenha(@RequestBody Map<String, String> corpo) {
    	administradorService.redefinirSenha(corpo.get("email"), corpo.get("token"), corpo.get("novaSenha"));
        return ResponseEntity.ok().build();
    }
    
    // Cadastro provisorio, sem UC formal - so para conseguirmos criar o primeiro
    // Administrador e testar o login. Precisa ser protegido/removido mais adiante.
    @PostMapping
    public ResponseEntity<AdministradorResponseDTO> cadastrarProvisorio(@RequestBody Administrador administrador) {
        administrador.setSenha(passwordEncoder.encode(administrador.getSenha()));
        Administrador salvo = administradorRepository.save(administrador);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AdministradorResponseDTO(salvo));
    }
}