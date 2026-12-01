package br.com.atelie.aplicacao;

import br.com.atelie.comum.RegraNegocioException;
import br.com.atelie.relatorio.AgrupamentoFaturamento;
import br.com.atelie.relatorio.dto.FaturamentoPeriodoResponse;
import br.com.atelie.relatorio.dto.ProdutoMaisVendidoResponse;
import br.com.atelie.venda.FormaPagamento;
import br.com.atelie.venda.Venda;
import br.com.atelie.venda.VendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServicoRelatorioVendaTest {

    private VendaRepository vendas;
    private ServicoRelatorioVenda servico;

    @BeforeEach
    void configurar() {
        vendas = mock(VendaRepository.class);
        servico = new ServicoRelatorioVenda(vendas);
    }

    @Test
    void agrupaFaturamentoPorDiaIncluindoDiasSemVenda() {
        LocalDate inicio = LocalDate.now();
        LocalDate fim = inicio.plusDays(2);
        when(vendas.findAllBySituacaoAndConcluidaEmGreaterThanEqualAndConcluidaEmLessThanOrderByConcluidaEmAscIdAsc(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of(venda(10L, "25.00")));

        List<FaturamentoPeriodoResponse> resultado = servico.faturamento(inicio, fim, AgrupamentoFaturamento.DIA);

        assertEquals(3, resultado.size());
        assertEquals(inicio, resultado.get(0).inicio());
        assertEquals(new BigDecimal("25.00"), resultado.get(0).faturamento());
        assertEquals(1, resultado.get(0).quantidadeVendas());
        assertEquals(BigDecimal.ZERO, resultado.get(1).faturamento());
        assertEquals(0, resultado.get(1).quantidadeVendas());
    }

    @Test
    void calculaGruposSemanaMesEPeriodoComLimitesParciais() {
        LocalDate inicio = LocalDate.now().withDayOfMonth(1).minusDays(1);
        LocalDate fim = inicio.plusDays(8);
        when(vendas.findAllBySituacaoAndConcluidaEmGreaterThanEqualAndConcluidaEmLessThanOrderByConcluidaEmAscIdAsc(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of());

        List<FaturamentoPeriodoResponse> semanas = servico.faturamento(inicio, fim, AgrupamentoFaturamento.SEMANA);
        assertTrue(semanas.size() >= 2 && semanas.size() <= 3);
        assertEquals(inicio, semanas.get(0).inicio());
        assertEquals(fim, semanas.get(semanas.size() - 1).fim());

        List<FaturamentoPeriodoResponse> meses = servico.faturamento(inicio, fim, AgrupamentoFaturamento.MES);
        assertEquals(2, meses.size());
        assertEquals(inicio, meses.get(0).inicio());
        assertEquals(inicio.withDayOfMonth(inicio.lengthOfMonth()), meses.get(0).fim());
        assertEquals(inicio.plusDays(1), meses.get(1).inicio());
        assertEquals(fim, meses.get(1).fim());

        List<FaturamentoPeriodoResponse> periodo = servico.faturamento(inicio, fim, AgrupamentoFaturamento.PERIODO);
        assertEquals(1, periodo.size());
        assertEquals(inicio, periodo.get(0).inicio());
        assertEquals(fim, periodo.get(0).fim());
    }

    @Test
    void agregaProdutosOrdenaDesempatesEAplicaLimite() {
        Venda primeira = new Venda(null);
        primeira.adicionarItem(1L, BigDecimal.ONE, new BigDecimal("10.00"));
        primeira.adicionarItem(2L, new BigDecimal("2"), new BigDecimal("5"));
        primeira.adicionarItem(1L, new BigDecimal("2"), new BigDecimal("5"));
        primeira.definirFormaPagamento(FormaPagamento.PIX);
        primeira.finalizar();
        Venda segunda = new Venda(null);
        segunda.adicionarItem(3L, new BigDecimal("1"), new BigDecimal("10"));
        segunda.adicionarItem(1L, new BigDecimal("1"), new BigDecimal("5"));
        segunda.definirFormaPagamento(FormaPagamento.PIX);
        segunda.finalizar();
        when(vendas.findAllBySituacaoAndConcluidaEmGreaterThanEqualAndConcluidaEmLessThanOrderByConcluidaEmAscIdAsc(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of(primeira, segunda));

        List<ProdutoMaisVendidoResponse> resultado = servico.produtosMaisVendidos(
                LocalDate.now(), LocalDate.now(), 2);

        assertEquals(List.of(1L, 2L), resultado.stream().map(ProdutoMaisVendidoResponse::produtoId).toList());
        assertEquals(new BigDecimal("4"), resultado.get(0).quantidadeVendida());
        assertEquals(new BigDecimal("25.00"), resultado.get(0).valorVendido());
        assertEquals(new BigDecimal("2"), resultado.get(1).quantidadeVendida());
    }

    @Test
    void validaDatasAgrupamentoELimiteDeProdutos() {
        LocalDate hoje = LocalDate.now();
        assertThrows(RegraNegocioException.class, () -> servico.listarVendas(null, hoje));
        assertThrows(RegraNegocioException.class, () -> servico.faturamento(hoje, null, AgrupamentoFaturamento.DIA));
        assertThrows(RegraNegocioException.class,
                () -> servico.produtosMaisVendidos(hoje.plusDays(1), hoje, 1));
        assertThrows(NullPointerException.class, () -> servico.faturamento(hoje, hoje, null));
        assertThrows(RegraNegocioException.class, () -> servico.produtosMaisVendidos(hoje, hoje, 0));
        assertThrows(RegraNegocioException.class, () -> servico.produtosMaisVendidos(hoje, hoje, 101));
    }

    @Test
    void consultaVendasConcluidasNoIntervaloInclusivo() {
        LocalDate inicio = LocalDate.now();
        LocalDate fim = inicio.plusDays(1);
        List<Venda> concluidas = List.of(venda(4L, "12.00"));
        when(vendas.findAllBySituacaoAndConcluidaEmGreaterThanEqualAndConcluidaEmLessThanOrderByConcluidaEmAscIdAsc(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(concluidas);

        assertEquals(concluidas, servico.listarVendas(inicio, fim));
        verify(vendas).findAllBySituacaoAndConcluidaEmGreaterThanEqualAndConcluidaEmLessThanOrderByConcluidaEmAscIdAsc(
                org.mockito.ArgumentMatchers.eq(br.com.atelie.venda.SituacaoVenda.CONCLUIDA),
                org.mockito.ArgumentMatchers.eq(inicio.atStartOfDay()),
                org.mockito.ArgumentMatchers.eq(fim.plusDays(1).atStartOfDay()));
    }

    private static Venda venda(Long produtoId, String preco) {
        Venda venda = new Venda(null);
        venda.adicionarItem(produtoId, BigDecimal.ONE, new BigDecimal(preco));
        venda.definirFormaPagamento(FormaPagamento.PIX);
        venda.finalizar();
        return venda;
    }
}
