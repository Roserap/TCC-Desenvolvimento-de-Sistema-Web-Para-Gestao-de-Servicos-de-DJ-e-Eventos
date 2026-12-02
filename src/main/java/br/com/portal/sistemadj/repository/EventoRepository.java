package br.com.portal.sistemadj.repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import br.com.portal.sistemadj.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
    // Metodo que ajudara a buscar eventos na mesma data para validar conflitos de agenda (RN08)
    List<Evento> findByData(LocalDate data);
    List<Evento> findByDataBetween(LocalDate dataInicio, LocalDate dataFim);
    @Query("SELECT COALESCE(SUM(e.valorContratado), 0) FROM Evento e " +
            "WHERE e.status <> br.com.portal.sistemadj.model.StatusEvento.CANCELADO " +
            "AND (:dataInicio IS NULL OR e.data >= :dataInicio) " +
            "AND (:dataFim IS NULL OR e.data <= :dataFim)")
     java.math.BigDecimal calcularFaturamentoAcumulado(
             @Param("dataInicio") LocalDate dataInicio, @Param("dataFim") LocalDate dataFim);

     @Query("SELECT COUNT(e) FROM Evento e " +
            "WHERE e.status <> br.com.portal.sistemadj.model.StatusEvento.CANCELADO " +
            "AND (:dataInicio IS NULL OR e.data >= :dataInicio) " +
            "AND (:dataFim IS NULL OR e.data <= :dataFim)")
     Long contarEventosNoPeriodo(
             @Param("dataInicio") LocalDate dataInicio, @Param("dataFim") LocalDate dataFim);
}
