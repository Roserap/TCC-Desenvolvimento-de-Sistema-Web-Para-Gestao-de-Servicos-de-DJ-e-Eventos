package br.com.portal.sistemadj.service;

import br.com.portal.sistemadj.model.Equipamento;
import br.com.portal.sistemadj.repository.EquipamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EquipamentoService {

    @Autowired
    private EquipamentoRepository equipamentoRepository;

    // UC12 - Cadastrar Equipamento
    public Equipamento salvarEquipamento(Equipamento equipamento) {
        if (equipamentoRepository.findByCodigo(equipamento.getCodigo()).isPresent()) {
            throw new RuntimeException("Erro: Codigo de equipamento ja cadastrado no sistema.");
        }
        return equipamentoRepository.save(equipamento);
    }

    // UC13 - Consultar Equipamento
    public List<Equipamento> listarTodos() {
        return equipamentoRepository.findAll();
    }

    public Optional<Equipamento> buscarPorId(Long id) {
        return equipamentoRepository.findById(id);
    }

    // UC14 - Alterar Equipamento
    public Equipamento atualizarEquipamento(Long id, Equipamento dadosAtualizados) {
        Equipamento existente = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento nao encontrado."));

        existente.setCodigo(dadosAtualizados.getCodigo());
        existente.setDescricao(dadosAtualizados.getDescricao());
        existente.setSituacao(dadosAtualizados.getSituacao());
        existente.setDisponibilidade(dadosAtualizados.getDisponibilidade());
        existente.setQuantidade(dadosAtualizados.getQuantidade());
        existente.setObservacoes(dadosAtualizados.getObservacoes());

        return equipamentoRepository.save(existente);
    }
}