package br.com.portal.sistemadj.repository;
import br.com.portal.sistemadj.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    // Metodo personalizado para a autenticacao (UC01)
    Optional<Profissional> findByEmail(String email);
    // Metodo para validar duplicidade de CPF no autocadastro (UC26)
    Optional<Profissional> findByCpf(String cpf);
}