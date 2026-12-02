package br.com.portal.sistemadj.dto;

import br.com.portal.sistemadj.model.Profissional;
import br.com.portal.sistemadj.model.StatusProfissional;

public class ProfissionalResponseDTO {

    private Long idProfissional;
    private String nome;
    private String cpf;
    private String telefoneWhatsapp;
    private String email;
    private StatusProfissional situacao;

    // Construtor que converte a Entidade em DTO (sem trazer a senha)
    public ProfissionalResponseDTO(Profissional profissional) {
        this.idProfissional = profissional.getIdProfissional();
        this.nome = profissional.getNome();
        this.cpf = profissional.getCpf();
        this.telefoneWhatsapp = profissional.getTelefoneWhatsapp();
        this.email = profissional.getEmail();
        this.situacao = profissional.getSituacao();
    }

    // Getters (sem setters - o DTO de resposta e so leitura)
    public Long getIdProfissional() {
        return idProfissional;
    }
    public String getNome() {
        return nome;
    }
    public String getCpf() {
        return cpf;
    }
    public String getTelefoneWhatsapp() {
        return telefoneWhatsapp;
    }
    public String getEmail() {
        return email;
    }
    public StatusProfissional getSituacao() {
        return situacao;
    }
}