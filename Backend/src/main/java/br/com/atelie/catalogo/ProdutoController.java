package br.com.atelie.catalogo;

import br.com.atelie.catalogo.dto.PrecoSugeridoRequest;
import br.com.atelie.catalogo.dto.PrecoSugeridoResponse;
import br.com.atelie.catalogo.dto.ProdutoCadastroRequest;
import br.com.atelie.catalogo.dto.ProdutoEdicaoRequest;
import br.com.atelie.catalogo.dto.ProdutoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {
    private final ServicoCatalogo servico;
    public ProdutoController(ServicoCatalogo servico) { this.servico = servico; }

    @GetMapping
    public List<ProdutoResponse> listar(@RequestParam(required = false) String nome,
                                       @RequestParam(required = false) Long categoriaId,
                                       @RequestParam(required = false) Boolean ativo,
                                       @RequestParam(required = false) String cor,
                                       @RequestParam(required = false) String tamanho,
                                       @RequestParam(required = false) BigDecimal precoMin,
                                       @RequestParam(required = false) BigDecimal precoMax,
                                       @RequestParam(required = false) Boolean disponivel) {
        return servico.listarProdutos(nome, categoriaId, ativo, cor, tamanho, precoMin, precoMax,
                disponivel);
    }

    @GetMapping("/{id}") public ProdutoResponse buscar(@PathVariable Long id) { return servico.buscarProduto(id); }

    /** RF29: calcula o preco sugerido na API, sem alterar o cadastro da peca. */
    @PostMapping("/{id}/preco-sugerido")
    public PrecoSugeridoResponse precoSugerido(@PathVariable Long id,
                                               @Valid @RequestBody PrecoSugeridoRequest request) {
        return servico.calcularPrecoSugerido(id, request);
    }

    @PostMapping("/{id}/aplicar-preco-sugerido")
    public ProdutoResponse aplicarPrecoSugerido(@PathVariable Long id,
                                                @Valid @RequestBody PrecoSugeridoRequest request) {
        return servico.aplicarPrecoSugerido(id, request);
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse criar(@Valid @RequestBody ProdutoCadastroRequest request) { return servico.criarProduto(request); }

    @PutMapping("/{id}")
    public ProdutoResponse editar(@PathVariable Long id, @Valid @RequestBody ProdutoEdicaoRequest request) {
        return servico.editarProduto(id, request);
    }

    @PatchMapping("/{id}/desativar")
    public ProdutoResponse desativar(@PathVariable Long id) { return servico.desativarProduto(id); }
}
