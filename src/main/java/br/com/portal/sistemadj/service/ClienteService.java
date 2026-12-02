package br.com.portal.sistemadj.service;

import br.com.portal.sistemadj.model.Cliente;
import br.com.portal.sistemadj.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    // Metodo de salvamento com a validacao de nao duplicidade exigida na documentação
    public Cliente salvarCliente(Cliente cliente) {
        Optional<Cliente> clienteExistente = clienteRepository.findByCpfCnpj(cliente.getCpfCnpj());
        if (clienteExistente.isPresent()) {
            throw new RuntimeException("Erro: Documento CPF/CNPJ ja cadastrado no sistema.");
        }
        return clienteRepository.save(cliente);
    }

    public Optional<Cliente> buscarPorCpfCnpj(String cpfCnpj) {
        return clienteRepository.findByCpfCnpj(cpfCnpj);
    }
}
