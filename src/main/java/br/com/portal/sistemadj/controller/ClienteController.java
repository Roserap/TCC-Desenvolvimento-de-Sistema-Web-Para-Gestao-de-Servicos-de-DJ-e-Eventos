package br.com.portal.sistemadj.controller;

import br.com.portal.sistemadj.model.Cliente;
import br.com.portal.sistemadj.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    // UC03 - Cadastrar Cliente
    @PostMapping
    public ResponseEntity<Cliente> cadastrar(@RequestBody Cliente cliente) {
        Cliente clienteSalvo = clienteService.salvarCliente(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteSalvo);
    }

    // UC04 - Consultar CPF/CNPJ
    @GetMapping("/{cpfCnpj}")
    public ResponseEntity<Cliente> consultarPorCpfCnpj(@PathVariable String cpfCnpj) {
        return clienteService.buscarPorCpfCnpj(cpfCnpj)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}