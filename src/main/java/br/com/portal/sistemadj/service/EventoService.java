package br.com.portal.sistemadj.service;
import java.time.LocalDate;
import br.com.portal.sistemadj.model.Evento;
import br.com.portal.sistemadj.model.StatusEvento;
import br.com.portal.sistemadj.repository.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EventoService {

    @Autowired
    private EventoRepository eventoRepository;

    // UC05 - Cadastrar Evento (aplica RN08/RN09)
    public Evento agendarEvento(Evento evento) {
        verificarConflito(evento, null);
        return eventoRepository.save(evento);
    }

    // UC09 - Consultar Evento
    public List<Evento> listarTodos() {
        return eventoRepository.findAll();
    }

    public Optional<Evento> buscarPorId(Long id) {
        return eventoRepository.findById(id);
    }

    // UC08 - Alterar Evento
    public Evento atualizarEvento(Long id, Evento dadosAtualizados) {
        Evento existente = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento nao encontrado."));

        // Monta uma copia temporaria com os novos horarios para checar conflito,
        // excluindo o proprio evento da checagem (senao ele sempre "conflitaria com ele mesmo")
        Evento comparacao = new Evento();
        comparacao.setData(dadosAtualizados.getData());
        comparacao.setHoraInicio(dadosAtualizados.getHoraInicio());
        comparacao.setHoraFim(dadosAtualizados.getHoraFim());
        verificarConflito(comparacao, id);

        existente.setCliente(dadosAtualizados.getCliente());
        existente.setData(dadosAtualizados.getData());
        existente.setHoraInicio(dadosAtualizados.getHoraInicio());
        existente.setHoraFim(dadosAtualizados.getHoraFim());
        existente.setValorContratado(dadosAtualizados.getValorContratado());
        existente.setEndereco(dadosAtualizados.getEndereco());

        return eventoRepository.save(existente);
    }

    // UC10 - Alterar Situacao do Evento (aplica RN18)
    public Evento alterarSituacao(Long id, StatusEvento novaSituacao) {
        Evento existente = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento nao encontrado."));
        existente.setStatus(novaSituacao);
        return eventoRepository.save(existente);
    }

    // Metodo interno reaproveitado pelo cadastro e pela alteracao (RN08/RN09/RN18)
    private void verificarConflito(Evento evento, Long idEventoAtual) {
        List<Evento> eventosDoDia = eventoRepository.findByData(evento.getData());

        for (Evento existente : eventosDoDia) {
            if (existente.getStatus() == StatusEvento.CANCELADO) {
                continue;
            }
            if (idEventoAtual != null && existente.getIdEvento().equals(idEventoAtual)) {
                continue; // nao compara o evento com ele mesmo, na alteracao
            }
            if (evento.getHoraInicio().isBefore(existente.getHoraFim()) &&
                evento.getHoraFim().isAfter(existente.getHoraInicio())) {
                throw new RuntimeException("Conflito de Agenda: Ja existe um evento planejado para este periodo.");
            }
        }
    }
    // UC18 - Consultar Agenda (filtro por periodo opcional)
    public List<Evento> consultarAgenda(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null) {
            return eventoRepository.findByDataBetween(dataInicio, dataFim);
        }
        return eventoRepository.findAll();
    }
}