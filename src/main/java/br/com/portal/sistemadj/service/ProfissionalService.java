package br.com.portal.sistemadj.service;
import br.com.portal.sistemadj.model.Profissional;
import java.time.LocalDateTime;
import java.util.List;
import br.com.portal.sistemadj.model.StatusProfissional;
import br.com.portal.sistemadj.repository.ProfissionalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class ProfissionalService {

    @Autowired
    private ProfissionalRepository profissionalRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // UC26 - Autocadastrar Profissional: entra sempre como PENDENTE
    public Profissional autocadastrar(Profissional profissional) {
        if (profissionalRepository.findByCpf(profissional.getCpf()).isPresent()) {
            throw new RuntimeException("Erro: CPF ja cadastrado no sistema.");
        }
        if (profissionalRepository.findByEmail(profissional.getEmail()).isPresent()) {
            throw new RuntimeException("Erro: E-mail ja cadastrado no sistema.");
        }
        profissional.setSenha(passwordEncoder.encode(profissional.getSenha()));
        profissional.setSituacao(StatusProfissional.PENDENTE);
        return profissionalRepository.save(profissional);
    }

    // UC01 - Autenticar Usuario (parte do Profissional)
    public Profissional autenticar(String email, String senhaTextoPuro) {
        Profissional profissional = profissionalRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Credenciais invalidas."));

        if (!passwordEncoder.matches(senhaTextoPuro, profissional.getSenha())) {
            throw new RuntimeException("Credenciais invalidas.");
        }

        if (profissional.getSituacao() == StatusProfissional.PENDENTE) {
            throw new RuntimeException("Cadastro pendente de aprovacao do Administrador.");
        }
        if (profissional.getSituacao() == StatusProfissional.BLOQUEADO) {
            throw new RuntimeException("Acesso bloqueado.");
        }

        return profissional;
    }

    // UC25 - Aprovar/Bloquear/Reativar Profissional
    public Profissional alterarSituacao(Long idProfissional, StatusProfissional novaSituacao) {
        Profissional profissional = profissionalRepository.findById(idProfissional)
                .orElseThrow(() -> new RuntimeException("Profissional nao encontrado."));
        profissional.setSituacao(novaSituacao);
        return profissionalRepository.save(profissional);
    }
    // UC22 - Cadastrar Profissional (pelo Administrador, entra como ATIVO)
    public Profissional cadastrarPorAdmin(Profissional profissional) {
        if (profissionalRepository.findByCpf(profissional.getCpf()).isPresent()) {
            throw new RuntimeException("Erro: CPF ja cadastrado no sistema.");
        }
        if (profissionalRepository.findByEmail(profissional.getEmail()).isPresent()) {
            throw new RuntimeException("Erro: E-mail ja cadastrado no sistema.");
        }
        profissional.setSenha(passwordEncoder.encode(profissional.getSenha()));
        profissional.setSituacao(StatusProfissional.ATIVO);
        return profissionalRepository.save(profissional);
    }

    // UC23 - Consultar Profissional
    public List<Profissional> listarTodos() {
        return profissionalRepository.findAll();
    }

    public Optional<Profissional> buscarPorId(Long id) {
        return profissionalRepository.findById(id);
    }

    // UC24 - Alterar Profissional
    public Profissional atualizarProfissional(Long id, Profissional dadosAtualizados) {
        Profissional existente = profissionalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profissional nao encontrado."));

        existente.setNome(dadosAtualizados.getNome());
        existente.setTelefoneWhatsapp(dadosAtualizados.getTelefoneWhatsapp());
        existente.setEmail(dadosAtualizados.getEmail());
        // cpf, senha e situacao NAO sao alterados por aqui de proposito:
        // cpf e identificador, senha e situacao ja tem fluxos proprios (UC25)

        return profissionalRepository.save(existente);
    }
    
    // UC-novo - Excluir Profissional (acao exclusiva do Administrador)
    public void excluirProfissional(Long id) {
        if (!profissionalRepository.existsById(id)) {
            throw new RuntimeException("Profissional nao encontrado.");
        }
        profissionalRepository.deleteById(id);
    }

    // UC-novo - Solicitar recuperacao de senha (gera token temporario)
    public String solicitarRecuperacaoSenha(String email) {
        Profissional profissional = profissionalRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("E-mail nao encontrado."));

        String token = gerarToken();
        profissional.setTokenRecuperacao(token);
        profissional.setTokenRecuperacaoExpiracao(LocalDateTime.now().plusMinutes(15));
        profissionalRepository.save(profissional);
        return token;
    }

    // UC-novo - Redefinir senha usando o token
    public void redefinirSenha(String email, String token, String novaSenha) {
        Profissional profissional = profissionalRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("E-mail nao encontrado."));

        if (profissional.getTokenRecuperacao() == null || !profissional.getTokenRecuperacao().equals(token)) {
            throw new RuntimeException("Codigo de recuperacao invalido.");
        }
        if (profissional.getTokenRecuperacaoExpiracao() == null
                || profissional.getTokenRecuperacaoExpiracao().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Codigo de recuperacao expirado. Solicite um novo.");
        }

        profissional.setSenha(passwordEncoder.encode(novaSenha));
        profissional.setTokenRecuperacao(null);
        profissional.setTokenRecuperacaoExpiracao(null);
        profissionalRepository.save(profissional);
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