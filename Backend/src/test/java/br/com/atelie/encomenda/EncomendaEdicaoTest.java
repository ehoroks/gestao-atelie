package br.com.atelie.encomenda;

import br.com.atelie.cliente.Cliente;
import br.com.atelie.comum.RegraNegocioException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EncomendaEdicaoTest {
    @Test
    void alteraDadosEnquantoNaoTerminal() {
        Cliente original = new Cliente("Ana", "85999990001", null);
        Cliente nova = new Cliente("Carla", "85999990002", null);
        LocalDate data = LocalDate.now();
        Encomenda e = new Encomenda(original, null, "Vestido", new BigDecimal("120"),
                data, data.plusDays(5), "Primeira versao");
        e.editarDados(nova, "Vestido floral", new BigDecimal("180.00"),
                data.plusDays(8), "Ajustar barra");
        assertSame(nova, e.getCliente());
        assertEquals("Vestido floral", e.getDescricao());
        assertEquals(new BigDecimal("180.00"), e.getValor());
        assertEquals("Ajustar barra", e.getObservacoes());
    }

    @Test
    void naoAlteraEncomendaEntregue() {
        Cliente cliente = new Cliente("Ana", "85999990001", null);
        LocalDate data = LocalDate.now();
        Encomenda e = new Encomenda(cliente, null, "Vestido", new BigDecimal("120"),
                data, data.plusDays(5), null);
        e.atualizarSituacao(SituacaoEncomenda.EM_PRODUCAO);
        e.atualizarSituacao(SituacaoEncomenda.PRONTA);
        e.atualizarSituacao(SituacaoEncomenda.ENTREGUE);
        assertThrows(RegraNegocioException.class, () ->
                e.editarDados(cliente, "Outro", BigDecimal.TEN, data.plusDays(10), null));
    }
}
