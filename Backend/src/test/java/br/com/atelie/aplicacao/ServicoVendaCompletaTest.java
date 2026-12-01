package br.com.atelie.aplicacao;

import br.com.atelie.catalogo.Produto;
import br.com.atelie.catalogo.ProdutoRepository;
import br.com.atelie.cliente.ClienteRepository;
import br.com.atelie.estoque.UnidadeMedida;
import br.com.atelie.venda.FormaPagamento;
import br.com.atelie.venda.Venda;
import br.com.atelie.venda.VendaRepository;
import br.com.atelie.venda.dto.VendaCompletaRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class ServicoVendaCompletaTest {
    @SuppressWarnings("unchecked")
    @Test
    void precoVemDoCatalogoENaoDoNavegador() {
        VendaRepository repo = mock(VendaRepository.class);
        ClienteRepository clientes = mock(ClienteRepository.class);
        ProdutoRepository produtos = mock(ProdutoRepository.class);
        ObjectProvider<EstoqueDaVenda> provider = mock(ObjectProvider.class);
        Produto catalogo = new Produto("Vestido", UnidadeMedida.UN,
                BigDecimal.ONE, null, new BigDecimal("190.00"));
        when(produtos.findById(10L)).thenReturn(Optional.of(catalogo));
        when(repo.save(any(Venda.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        ServicoVenda servico = new ServicoVenda(repo, clientes, provider, produtos);
        VendaCompletaRequest pedido = new VendaCompletaRequest(null,
                List.of(new VendaCompletaRequest.Item(10L, BigDecimal.ONE)),
                BigDecimal.TEN, FormaPagamento.PIX);
        Venda venda = servico.abrirCompleta(pedido);
        assertEquals(new BigDecimal("190.00"), venda.getItens().get(0).getPrecoUnitario());
        assertEquals(0, new BigDecimal("180.00").compareTo(venda.calcularValorFinal()));
        assertEquals(FormaPagamento.PIX, venda.getFormaPagamento());
    }
}
