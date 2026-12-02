package br.com.portal.sistemadj.service;

import br.com.portal.sistemadj.model.Equipamento;
import br.com.portal.sistemadj.model.Evento;
import br.com.portal.sistemadj.model.EventoEquipamento;
import br.com.portal.sistemadj.model.SituacaoEquipamento;
import br.com.portal.sistemadj.repository.EquipamentoRepository;
import br.com.portal.sistemadj.repository.EventoEquipamentoRepository;
import br.com.portal.sistemadj.repository.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EventoEquipamentoService {

    @Autowired
    private EventoEquipamentoRepository eventoEquipamentoRepository;

    @Autowired
    private EquipamentoRepository equipamentoRepository;

    @Autowired
    private EventoRepository eventoRepository;

    // UC15 - Associar Equipamento ao Evento (aplica RN11, RN12, RN13, RN19)
    public EventoEquipamento associarEquipamentoAoEvento(EventoEquipamento novaReserva) {

        Equipamento equipamento = equipamentoRepository.findById(novaReserva.getEquipamento().getIdEquipamento())
                .orElseThrow(() -> new RuntimeException("Equipamento nao encontrado."));

        Evento evento = eventoRepository.findById(novaReserva.getEvento().getIdEvento())
                .orElseThrow(() -> new RuntimeException("Evento nao encontrado."));

        if (equipamento.getSituacao() != SituacaoEquipamento.ATIVO) {
            throw new RuntimeException("Equipamento indisponivel: situacao " + equipamento.getSituacao());
        }

        int quantidadeDisponivel = calcularQuantidadeDisponivel(
                equipamento.getIdEquipamento(), evento.getData(), evento.getHoraInicio(), evento.getHoraFim());

        if (novaReserva.getQuantidade() > quantidadeDisponivel) {
            throw new RuntimeException(
                "Quantidade indisponivel para o periodo: solicitado " + novaReserva.getQuantidade() +
                ", disponivel " + quantidadeDisponivel + " (de " + equipamento.getQuantidade() + " no total).");
        }

        novaReserva.setEquipamento(equipamento);
        novaReserva.setEvento(evento);

        return eventoEquipamentoRepository.save(novaReserva);
    }

    // Metodo interno reaproveitado por associar (UC15), verificar (UC16) e consultar (UC17)
    private int calcularQuantidadeDisponivel(Long idEquipamento, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        List<EventoEquipamento> reservasNaData = eventoEquipamentoRepository
                .findReservasAtivasPorEquipamentoEData(idEquipamento, data);

        int quantidadeJaComprometida = 0;
        for (EventoEquipamento reservaExistente : reservasNaData) {
            boolean horarioSeSobrepoe =
                    horaInicio.isBefore(reservaExistente.getEvento().getHoraFim()) &&
                    horaFim.isAfter(reservaExistente.getEvento().getHoraInicio());
            if (horarioSeSobrepoe) {
                quantidadeJaComprometida += reservaExistente.getQuantidade();
            }
        }

        Equipamento equipamento = equipamentoRepository.findById(idEquipamento)
                .orElseThrow(() -> new RuntimeException("Equipamento nao encontrado."));

        return equipamento.getQuantidade() - quantidadeJaComprometida;
    }

    // Consulta complementar ao UC15 - lista o que ja esta associado a um evento
    public List<EventoEquipamento> listarPorEvento(Long idEvento) {
        return eventoEquipamentoRepository.findByEventoIdEvento(idEvento);
    }
    // UC16 - Verificar Disponibilidade (um equipamento especifico, sem criar associacao)
    public Map<String, Object> verificarDisponibilidade(Long idEquipamento, LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        Equipamento equipamento = equipamentoRepository.findById(idEquipamento)
                .orElseThrow(() -> new RuntimeException("Equipamento nao encontrado."));

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("idEquipamento", equipamento.getIdEquipamento());
        resultado.put("codigo", equipamento.getCodigo());
        resultado.put("situacao", equipamento.getSituacao());

        // RN13 - equipamento em manutencao ou inativo esta sempre indisponivel
        if (equipamento.getSituacao() != SituacaoEquipamento.ATIVO) {
            resultado.put("quantidadeDisponivel", 0);
            resultado.put("disponivel", false);
            return resultado;
        }

        int quantidadeDisponivel = calcularQuantidadeDisponivel(idEquipamento, data, horaInicio, horaFim);
        resultado.put("quantidadeDisponivel", quantidadeDisponivel);
        resultado.put("disponivel", quantidadeDisponivel > 0);
        return resultado;
    }

    // UC17 - Consultar Disponibilidade (todos os equipamentos, para uma data)
    public List<Map<String, Object>> consultarDisponibilidadeGeral(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        List<Equipamento> todos = equipamentoRepository.findAll();
        List<Map<String, Object>> resultado = new ArrayList<>();

        for (Equipamento equipamento : todos) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("idEquipamento", equipamento.getIdEquipamento());
            item.put("codigo", equipamento.getCodigo());
            item.put("descricao", equipamento.getDescricao());
            item.put("situacao", equipamento.getSituacao());
            item.put("quantidadeTotal", equipamento.getQuantidade());

            if (equipamento.getSituacao() != SituacaoEquipamento.ATIVO) {
                item.put("quantidadeDisponivel", 0);
            } else {
                int quantidadeDisponivel = calcularQuantidadeDisponivel(
                        equipamento.getIdEquipamento(), data, horaInicio, horaFim);
                item.put("quantidadeDisponivel", quantidadeDisponivel);
            }
            resultado.add(item);
        }
        return resultado;
    }
}