package br.com.atelie.estoque;

import br.com.atelie.catalogo.Insumo;
import br.com.atelie.catalogo.Produto;
import br.com.atelie.comum.RegraNegocioException;
import br.com.atelie.estoque.dto.EntradaComCustoRequest;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntradaComCustoTest {
    @Test void registraEntradaECustoJuntos() {
        ItemEstoqueRepository itens = mock(ItemEstoqueRepository.class);
        MovimentacaoEstoqueRepository movimentos = mock(MovimentacaoEstoqueRepository.class);
        Insumo insumo = new Insumo("Tecido", UnidadeMedida.M, BigDecimal.ZERO,
                new BigDecimal("10.00"));
        when(itens.buscarPorIdParaAtualizacao(3L)).thenReturn(Optional.of(insumo));
        var servico = new ServicoGestaoEstoque(itens, movimentos);
        servico.entradaComCusto(3L, new EntradaComCustoRequest(
                new BigDecimal("2.000"), "Compra", new BigDecimal("12.50")));
        assertEquals(0, new BigDecimal("2").compareTo(insumo.getQuantidade()));
        assertEquals(0, new BigDecimal("12.50").compareTo(insumo.getCustoUnitario()));
        verify(movimentos).saveAndFlush(any(MovimentacaoEstoque.class));
    }

    @Test void rejeitaCustoSeItemForProduto() {
        ItemEstoqueRepository itens = mock(ItemEstoqueRepository.class);
        MovimentacaoEstoqueRepository movimentos = mock(MovimentacaoEstoqueRepository.class);
        Produto p = new Produto("Vestido", UnidadeMedida.UN, BigDecimal.ZERO, null, BigDecimal.TEN);
        when(itens.buscarPorIdParaAtualizacao(4L)).thenReturn(Optional.of(p));
        var servico = new ServicoGestaoEstoque(itens, movimentos);
        assertThrows(RegraNegocioException.class, () -> servico.entradaComCusto(4L,
                new EntradaComCustoRequest(BigDecimal.ONE, null, BigDecimal.ONE)));
        verifyNoInteractions(movimentos);
    }
}
