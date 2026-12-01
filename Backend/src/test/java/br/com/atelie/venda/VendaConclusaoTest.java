package br.com.atelie.venda;

import br.com.atelie.comum.RegraNegocioException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class VendaConclusaoTest {
    @Test
    void conclusaoGravaADataEfetiva() {
        Venda venda = new Venda(null);
        venda.adicionarItem(10L, BigDecimal.ONE, new BigDecimal("150.00"));
        venda.definirFormaPagamento(FormaPagamento.PIX);
        assertNull(venda.getConcluidaEm());
        venda.finalizar();
        assertNotNull(venda.getConcluidaEm());
        assertEquals(SituacaoVenda.CONCLUIDA, venda.getSituacao());
    }

    @Test
    void descontoInvalidoAposRemoverItemImpedeFinalizacao() {
        Venda venda = new Venda(null);
        ItemVenda maior = venda.adicionarItem(10L, BigDecimal.ONE, new BigDecimal("200.00"));
        venda.adicionarItem(11L, BigDecimal.ONE, new BigDecimal("50.00"));
        venda.aplicarDesconto(new BigDecimal("180.00"));
        venda.definirFormaPagamento(FormaPagamento.PIX);
        // Nos testes de dominio, atribui o ID que o JPA geraria ao persistir.
        org.springframework.test.util.ReflectionTestUtils.setField(maior, "id", 12L);
        venda.removerItem(12L);
        assertThrows(RegraNegocioException.class, venda::finalizar);
        assertNull(venda.getConcluidaEm());
    }
}
