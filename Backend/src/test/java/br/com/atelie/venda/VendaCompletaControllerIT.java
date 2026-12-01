package br.com.atelie.venda;

import br.com.atelie.catalogo.Produto;
import br.com.atelie.catalogo.ProdutoRepository;
import br.com.atelie.estoque.UnidadeMedida;
import br.com.atelie.infra.teste.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Testa seguranca de preco e rollback de uma venda parcialmente invalida. */
class VendaCompletaControllerIT extends IntegrationTestBase {
    @Autowired ProdutoRepository produtos;
    @Autowired VendaRepository vendas;

    @Test void usaPrecoDoCatalogoNaoDoNavegador() throws Exception {
        Produto p = produtos.saveAndFlush(new Produto("Vestido testado", UnidadeMedida.UN,
                BigDecimal.ZERO, null, new BigDecimal("80.00")));
        mockMvc.perform(post("/api/vendas/completa")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"itens":[{"produtoId":%d,"quantidade":2}],
                     "desconto":10.00,"formaPagamento":"PIX"}
                    """.formatted(p.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(80.00))
                .andExpect(jsonPath("$.valorFinal").value(150.00));
    }

    @Test void produtoInexistenteReverteVendaInteira() throws Exception {
        Produto p = produtos.saveAndFlush(new Produto("Camisa testada", UnidadeMedida.UN,
                BigDecimal.ZERO, null, new BigDecimal("40.00")));
        long quantidadeAntes = vendas.count();
        mockMvc.perform(post("/api/vendas/completa")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"itens":[{"produtoId":%d,"quantidade":1},
                              {"produtoId":999999999,"quantidade":1}],
                     "formaPagamento":"PIX"}
                    """.formatted(p.getId())))
                .andExpect(status().isNotFound());
        assertThat(vendas.count()).isEqualTo(quantidadeAntes);
    }
}
