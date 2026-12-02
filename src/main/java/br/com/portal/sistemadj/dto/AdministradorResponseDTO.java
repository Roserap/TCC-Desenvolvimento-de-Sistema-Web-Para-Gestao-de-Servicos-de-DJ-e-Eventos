package br.com.portal.sistemadj.dto;

import br.com.portal.sistemadj.model.Administrador;

public class AdministradorResponseDTO {

    private Long idAdministrador;
    private String nome;
    private String email;

    public AdministradorResponseDTO(Administrador administrador) {
        this.idAdministrador = administrador.getIdAdministrador();
        this.nome = administrador.getNome();
        this.email = administrador.getEmail();
    }

    public Long getIdAdministrador() {
        return idAdministrador;
    }
    public String getNome() {
        return nome;
    }
    public String getEmail() {
        return email;
    }
}