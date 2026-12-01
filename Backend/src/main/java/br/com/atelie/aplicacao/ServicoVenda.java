package br.com.atelie.aplicacao;

import br.com.atelie.cliente.ClienteRepository;
import br.com.atelie.catalogo.Produto;
import br.com.atelie.catalogo.ProdutoRepository;
import br.com.atelie.comum.RegraNegocioException;
import br.com.atelie.venda.dto.VendaCompletaRequest;
import br.com.atelie.comum.RecursoNaoEncontradoException;
import br.com.atelie.venda.FormaPagamento;
import br.com.atelie.venda.ItemVenda;
import br.com.atelie.venda.Venda;
import br.com.atelie.venda.VendaRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Casos de uso da Trilha B (B4-B8): agregado Venda, manipulacao de itens,
 * desconto/pagamento, finalizacao e cancelamento.
 *
 * Toda alteracao de item passa por `Venda.adicionarItem`/`removerItem`, que
 * bloqueiam a operacao quando a venda nao esta em aberto.
 *
 * A finalizacao (B7) orquestra a integracao I1 atraves da porta
 * {@link EstoqueDaVenda}. Sem implementacao da porta, a operacao falha com
 * HTTP 503 em vez de concluir a venda sem baixar o estoque.
 */
@Service
public class ServicoVenda {

    private final VendaRepository vendas;
    private final ClienteRepository clientes;
    private final EstoqueDaVenda estoqueDaVenda;
    private final ProdutoRepository produtos;

    @Autowired
    public ServicoVenda(VendaRepository vendas, ClienteRepository clientes,
                        ObjectProvider<EstoqueDaVenda> estoqueDaVenda,
                        ProdutoRepository produtos) {
        this(vendas, clientes, Objects.requireNonNull(
                estoqueDaVenda, "provedor da porta de estoque e obrigatorio").getIfAvailable(), produtos);
    }

    private ServicoVenda(VendaRepository vendas, ClienteRepository clientes,
                         EstoqueDaVenda estoqueDaVenda, ProdutoRepository produtos) {
        this.vendas = Objects.requireNonNull(vendas, "repositorio de vendas e obrigatorio");
        this.clientes = Objects.requireNonNull(clientes, "repositorio de clientes e obrigatorio");
        this.estoqueDaVenda = estoqueDaVenda;
        this.produtos = produtos;
    }

    /** Construtor mantido para testes antigos sem contexto Spring. */
    ServicoVenda(VendaRepository vendas, ClienteRepository clientes) {
        this(vendas, clientes, (EstoqueDaVenda) null, null);
    }

    @Transactional
    public Venda abrir(Long clienteId) {
        if (clienteId != null && !clientes.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente", clienteId);
        }
        return vendas.save(new Venda(clienteId));
    }

    /** Cria o rascunho completo em uma unica transacao, sem vendas orfas. */
    @Transactional
    public Venda abrirCompleta(VendaCompletaRequest pedido) {
        if (produtos == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catalogo indisponivel");
        }
        if (pedido.clienteId() != null && !clientes.existsById(pedido.clienteId())) {
            throw new RecursoNaoEncontradoException("Cliente", pedido.clienteId());
        }
        Venda venda = vendas.save(new Venda(pedido.clienteId()));
        for (VendaCompletaRequest.Item item : pedido.itens()) {
            Produto produto = produtos.findById(item.produtoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", item.produtoId()));
            if (!produto.isAtivo()) {
                throw new RegraNegocioException("produto desativado: " + produto.getNome());
            }
            // O preco e obtido no servidor, jamais informado pelo navegador.
            venda.adicionarItem(item.produtoId(), item.quantidade(), produto.getPreco());
        }
        venda.aplicarDesconto(pedido.desconto() == null ? BigDecimal.ZERO : pedido.desconto());
        venda.definirFormaPagamento(pedido.formaPagamento());
        vendas.flush();
        return venda;
    }

    @Transactional(readOnly = true)
    public Venda buscarPorId(Long id) {
        return vendas.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda", id));
    }

    @Transactional(readOnly = true)
    public List<Venda> listar() {
        return vendas.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public List<Venda> historico() {
        return vendas.listarHistorico();
    }

    @Transactional(readOnly = true)
    public List<Venda> historicoDoCliente(Long clienteId) {
        if (!clientes.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente", clienteId);
        }
        return vendas.listarHistoricoDoCliente(clienteId);
    }

    @Transactional
    public ItemVenda adicionarItem(Long vendaId, Long produtoId,
                                   BigDecimal quantidade, BigDecimal precoAtualDoProduto) {
        Venda venda = buscarPorId(vendaId);
        ItemVenda item = venda.adicionarItem(produtoId, quantidade, precoAtualDoProduto);
        // A venda ja esta gerenciada; flush cascateia o PERSIST e devolve o id ao item.
        vendas.flush();
        return item;
    }

    @Transactional
    public void removerItem(Long vendaId, Long itemId) {
        Venda venda = buscarPorId(vendaId);
        venda.removerItem(itemId);
        vendas.flush();
    }

    @Transactional
    public Venda aplicarDesconto(Long vendaId, BigDecimal valor) {
        Venda venda = buscarPorId(vendaId);
        venda.aplicarDesconto(valor);
        vendas.flush();
        return venda;
    }

    @Transactional
    public Venda definirFormaPagamento(Long vendaId, FormaPagamento formaPagamento) {
        Venda venda = buscarPorId(vendaId);
        venda.definirFormaPagamento(formaPagamento);
        vendas.flush();
        return venda;
    }

    @Transactional(readOnly = true)
    public String gerarComprovante(Long vendaId) {
        return buscarPorId(vendaId).gerarComprovante();
    }

    /**
     * B7: finaliza a venda (validacoes no dominio) e dispara a baixa de
     * estoque pela porta {@link EstoqueDaVenda}.
     *
     * Tudo roda na mesma transacao: se a baixa falhar com
     * `EstoqueInsuficienteException`, o rollback desfaz a transicao da venda.
     */
    @Transactional
    public Venda finalizar(Long vendaId) {
        Venda venda = buscarPorIdParaAtualizacao(vendaId);
        venda.validarFinalizacao();
        if (estoqueDaVenda == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Integracao com estoque indisponivel; venda nao foi finalizada");
        }

        estoqueDaVenda.baixarItensDaVenda(venda);
        venda.finalizar();

        vendas.flush();
        return venda;
    }

    /** B8: estorna o estoque e registra o cancelamento na mesma transacao. */
    @Transactional
    public Venda cancelar(Long vendaId, LocalDateTime data, String motivo) {
        Venda venda = buscarPorIdParaAtualizacao(vendaId);
        venda.validarCancelamento(data, motivo);
        if (estoqueDaVenda == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Integracao com estoque indisponivel; venda nao foi cancelada");
        }

        estoqueDaVenda.estornarItensDaVenda(venda);
        venda.cancelar(data, motivo);
        vendas.flush();
        return venda;
    }

    private Venda buscarPorIdParaAtualizacao(Long id) {
        return vendas.buscarPorIdParaAtualizacao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda", id));
    }
}
