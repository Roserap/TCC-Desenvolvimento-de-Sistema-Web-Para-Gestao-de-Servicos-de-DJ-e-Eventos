package br.com.portal.sistemadj.service;

import br.com.portal.sistemadj.repository.EventoEquipamentoRepository;
import br.com.portal.sistemadj.repository.EventoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RelatorioService {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private EventoEquipamentoRepository eventoEquipamentoRepository;

    // UC19 - Gerar Relatorios (indicadores do Painel do Profissional, conforme item 5.6)
    public Map<String, Object> gerarDashboard(LocalDate dataInicio, LocalDate dataFim) {
        Map<String, Object> dashboard = new LinkedHashMap<>();

        BigDecimal faturamento = eventoRepository.calcularFaturamentoAcumulado(dataInicio, dataFim);
        Long totalEventos = eventoRepository.contarEventosNoPeriodo(dataInicio, dataFim);

        dashboard.put("faturamentoAcumulado", faturamento);
        dashboard.put("quantidadeEventosNoPeriodo", totalEventos);

        List<Map<String, Object>> equipamentosMaisUtilizados = new ArrayList<>();
        List<Object[]> resultadoBruto = eventoEquipamentoRepository.buscarEquipamentosMaisUtilizados();

        int limite = 5; // top 5 equipamentos mais usados
        for (int i = 0; i < resultadoBruto.size() && i < limite; i++) {
            Object[] linha = resultadoBruto.get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("idEquipamento", linha[0]);
            item.put("codigo", linha[1]);
            item.put("descricao", linha[2]);
            item.put("totalUtilizado", linha[3]);
            equipamentosMaisUtilizados.add(item);
        }
        dashboard.put("equipamentosMaisUtilizados", equipamentosMaisUtilizados);

        return dashboard;
    }
}