package br.com.atelie.catalogo;

import br.com.atelie.catalogo.dto.PrecoSugeridoRequest;
import br.com.atelie.catalogo.dto.PrecoSugeridoResponse;
import br.com.atelie.catalogo.dto.ProdutoCadastroRequest;
import br.com.atelie.catalogo.dto.ProdutoResponse;
import br.com.atelie.comum.RecursoNaoEncontradoException;
import br.com.atelie.estoque.UnidadeMedida;
import br.com.atelie.fixtures.InsumoFake;
import br.com.atelie.fixtures.ProdutoFake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicoCatalogoTest {

    private static BigDecimal d(String n) { return new BigDecimal(n); }

    @Mock private ProdutoRepository produtos;
    @Mock private CategoriaRepository categorias;
    @Mock private InsumoRepository insumos;

    private ServicoCatalogo servico;

    @BeforeEach
    void setUp() {
        servico = new ServicoCatalogo(produtos, categorias, insumos);
    }

    @Test
    void filtroDisponivelConsideraAtivoESaldoPositivo() {
        var comSaldo = new ProdutoFake("Disponivel", d("100"));
        comSaldo.comSaldo(3);
        var semSaldo = new ProdutoFake("Sem estoque", d("100"));
        var desativado = new ProdutoFake("Desativado", d("100"));
        desativado.comSaldo(5);
        desativado.desativar();
        when(produtos.findAll()).thenReturn(List.of(comSaldo, semSaldo, desativado));

        List<ProdutoResponse> disponiveis = servico.listarProdutos(
                null, null, null, null, null, null, null, true);
        assertThat(disponiveis).extracting(ProdutoResponse::nome).containsExactly("Disponivel");

        List<ProdutoResponse> indisponiveis = servico.listarProdutos(
                null, null, null, null, null, null, null, false);
        assertThat(indisponiveis).extracting(ProdutoResponse::nome)
                .containsExactly("Desativado", "Sem estoque");
    }

    @Test
    void cadastroComQuantidadeRegistraEntradaInicialNoHistorico() {
        when(produtos.saveAndFlush(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));
        var request = new ProdutoCadastroRequest("Vestido", UnidadeMedida.UN, d("1"), d("5"),
                null, d("120"), null, null, null, "foto.png");

        ProdutoResponse salvo = servico.criarProduto(request);

        assertThat(salvo.quantidade()).isEqualByComparingTo(d("5"));
        assertThat(salvo.estoqueBaixo()).isFalse();
    }

    @Test
    void cadastroSemQuantidadeComecaComSaldoZero() {
        when(produtos.saveAndFlush(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));
        var request = new ProdutoCadastroRequest("Vestido", UnidadeMedida.UN, d("1"), null,
                null, d("120"), null, null, null, null);

        ProdutoResponse salvo = servico.criarProduto(request);

        assertThat(salvo.quantidade()).isEqualByComparingTo(d("0"));
    }

    @Test
    void precoSugeridoUsaComposicaoDoDominioSemAlterarOCadastro() {
        var produto = new ProdutoFake("Vestido", d("120"));
        var tecido = new InsumoFake("Tecido", UnidadeMedida.M, d("10"), d("100"));
        when(produtos.findById(1L)).thenReturn(Optional.of(produto));
        when(insumos.findById(2L)).thenReturn(Optional.of(tecido));

        PrecoSugeridoResponse resposta = servico.calcularPrecoSugerido(1L, new PrecoSugeridoRequest(
                List.of(new PrecoSugeridoRequest.Material(2L, d("2"))),
                d("10"), d("60"), null));

        assertThat(resposta.produtoNome()).isEqualTo("Vestido");
        assertThat(resposta.custoMateriais()).isEqualByComparingTo(d("20"));
        assertThat(resposta.precoSugerido()).isEqualByComparingTo(d("35.20"));
        assertThat(resposta.precoFinal()).isEqualByComparingTo(d("35.20"));
        assertThat(resposta.precoAjustado()).isNull();
        assertThat(produto.getPreco()).isEqualByComparingTo(d("120"));
    }

    @Test
    void precoAjustadoVenceOSugeridoSemMudarOValorCalculado() {
        var produto = new ProdutoFake("Saia", d("50"));
        var linha = new InsumoFake("Linha", UnidadeMedida.G, d("0.50"), d("100"));
        when(produtos.findById(1L)).thenReturn(Optional.of(produto));
        when(insumos.findById(2L)).thenReturn(Optional.of(linha));

        PrecoSugeridoResponse resposta = servico.calcularPrecoSugerido(1L, new PrecoSugeridoRequest(
                List.of(new PrecoSugeridoRequest.Material(2L, d("10"))),
                d("10"), d("60"), d("40")));

        assertThat(resposta.custoMateriais()).isEqualByComparingTo(d("5"));
        assertThat(resposta.precoSugerido()).isEqualByComparingTo(d("8.80"));
        assertThat(resposta.precoAjustado()).isEqualByComparingTo(d("40.00"));
        assertThat(resposta.precoFinal()).isEqualByComparingTo(d("40.00"));
        assertThat(produto.getPreco()).isEqualByComparingTo(d("50"));
    }

    @Test
    void precoSugeridoDeProdutoInexistenteRetorna404() {
        when(produtos.findById(99L)).thenReturn(Optional.empty());
        PrecoSugeridoRequest request = new PrecoSugeridoRequest(
                List.of(new PrecoSugeridoRequest.Material(2L, BigDecimal.ONE)),
                BigDecimal.ZERO, BigDecimal.ZERO, null);

        assertThatThrownBy(() -> servico.calcularPrecoSugerido(99L, request))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
