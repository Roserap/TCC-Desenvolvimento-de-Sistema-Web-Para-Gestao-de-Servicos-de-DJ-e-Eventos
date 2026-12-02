package br.com.portal.sistemadj.repository;

import br.com.portal.sistemadj.model.EventoEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventoEquipamentoRepository extends JpaRepository<EventoEquipamento, Long> {

    // Busca reservas do mesmo equipamento na mesma data, ignorando eventos cancelados (RN18)
    // usado para calcular disponibilidade por periodo (RN11, RN12, RN19)
    @Query("SELECT ee FROM EventoEquipamento ee " +
           "WHERE ee.equipamento.idEquipamento = :idEquipamento " +
           "AND ee.evento.data = :data " +
           "AND ee.evento.status <> br.com.portal.sistemadj.model.StatusEvento.CANCELADO")
    List<EventoEquipamento> findReservasAtivasPorEquipamentoEData(
            @Param("idEquipamento") Long idEquipamento,
            @Param("data") LocalDate data);
    List<EventoEquipamento> findByEventoIdEvento(Long idEvento);
    
    @Query("SELECT ee.equipamento.idEquipamento, ee.equipamento.codigo, ee.equipamento.descricao, SUM(ee.quantidade) " +
            "FROM EventoEquipamento ee " +
            "WHERE ee.evento.status <> br.com.portal.sistemadj.model.StatusEvento.CANCELADO " +
            "GROUP BY ee.equipamento.idEquipamento, ee.equipamento.codigo, ee.equipamento.descricao " +
            "ORDER BY SUM(ee.quantidade) DESC")
     List<Object[]> buscarEquipamentosMaisUtilizados();
}