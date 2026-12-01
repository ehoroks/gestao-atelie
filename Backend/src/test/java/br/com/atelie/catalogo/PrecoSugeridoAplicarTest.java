package br.com.atelie.catalogo;

import br.com.atelie.catalogo.dto.PrecoSugeridoRequest;
import br.com.atelie.estoque.UnidadeMedida;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PrecoSugeridoAplicarTest {
    @Test void aplicaPrecoCalculadoNoServidor() {
        ProdutoRepository produtos = mock(ProdutoRepository.class);
        CategoriaRepository categorias = mock(CategoriaRepository.class);
        InsumoRepository insumos = mock(InsumoRepository.class);
        Produto p = new Produto("Vestido", UnidadeMedida.UN, BigDecimal.ONE,
                null, new BigDecimal("5.00"));
        Insumo i = new Insumo("Tecido", UnidadeMedida.M, BigDecimal.ZERO,
                new BigDecimal("10.00"));
        when(produtos.buscarPorIdParaAtualizacao(1L)).thenReturn(Optional.of(p));
        when(produtos.findById(1L)).thenReturn(Optional.of(p));
        when(insumos.findById(2L)).thenReturn(Optional.of(i));
        var pedido = new PrecoSugeridoRequest(
                List.of(new PrecoSugeridoRequest.Material(2L, new BigDecimal("2.000"))),
                new BigDecimal("10"), new BigDecimal("60"), null);
        var servico = new ServicoCatalogo(produtos, categorias, insumos);
        var resultado = servico.aplicarPrecoSugerido(1L, pedido);
        assertEquals(0, new BigDecimal("35.20").compareTo(resultado.preco()));
        assertEquals(0, new BigDecimal("35.20").compareTo(p.getPreco()));
        verify(produtos).flush();
    }
}
