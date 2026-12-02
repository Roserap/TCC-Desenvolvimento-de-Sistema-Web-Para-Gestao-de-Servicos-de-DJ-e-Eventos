package br.com.portal.sistemadj.repository;

import br.com.portal.sistemadj.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    // Metodo para validar a RN02 e RN03 (Consulta previa de CPF/CNPJ)
    Optional<Cliente> findByCpfCnpj(String cpfCnpj);
}
