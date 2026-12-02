package br.com.portal.sistemadj.service;

import br.com.portal.sistemadj.model.Administrador;
import java.time.LocalDateTime;
import br.com.portal.sistemadj.repository.AdministradorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdministradorService {

    @Autowired
    private AdministradorRepository administradorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // UC01 - Autenticar Usuario (parte do Administrador)
    public Administrador autenticar(String email, String senhaTextoPuro) {
        Administrador administrador = administradorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Credenciais invalidas."));

        if (!passwordEncoder.matches(senhaTextoPuro, administrador.getSenha())) {
            throw new RuntimeException("Credenciais invalidas.");
        }
        
        return administrador;
    }
    
    // UC-novo - Solicitar recuperacao de senha (gera token temporario)
    public String solicitarRecuperacaoSenha(String email) {
    	Administrador administrador = administradorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("E-mail nao encontrado."));

        String token = gerarToken();
        administrador.setTokenRecuperacao(token);
        administrador.setTokenRecuperacaoExpiracao(LocalDateTime.now().plusMinutes(15));
        administradorRepository.save(administrador);
        return token;
    }

    // UC-novo - Redefinir senha usando o token
    public void redefinirSenha(String email, String token, String novaSenha) {
    	Administrador administrador = administradorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("E-mail nao encontrado."));

        if (administrador.getTokenRecuperacao() == null || !administrador.getTokenRecuperacao().equals(token)) {
            throw new RuntimeException("Codigo de recuperacao invalido.");
        }
        if (administrador.getTokenRecuperacaoExpiracao() == null
                || administrador.getTokenRecuperacaoExpiracao().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Codigo de recuperacao expirado. Solicite um novo.");
        }

        administrador.setSenha(passwordEncoder.encode(novaSenha));
        administrador.setTokenRecuperacao(null);
        administrador.setTokenRecuperacaoExpiracao(null);
        administradorRepository.save(administrador);
    }

    private String gerarToken() {
        String caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        java.security.SecureRandom random = new java.security.SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(caracteres.charAt(random.nextInt(caracteres.length())));
        }
        return sb.toString();
    }
}

