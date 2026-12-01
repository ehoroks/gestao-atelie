import { beforeEach, describe, expect, it, vi } from 'vitest'

const mocks = vi.hoisted(() => ({ api: vi.fn(), query: vi.fn((params) => {
  const query = new URLSearchParams(Object.entries(params).filter(([, value]) => value !== null && value !== undefined).map(([key, value]) => [key, String(value)]))
  return query.size ? `?${query}` : ''
}) }))

vi.mock('../api', () => mocks)
vi.mock('../utils/formato', () => ({ agoraLocalISO: () => '2026-12-01T10:00:00' }))

import {
  auth, categorias, clientes, encomendas, estoque, fotos, insumos, produtos,
  precoSugerido, relatorios, situacaoEncomenda, usuarios, vendas,
  UNIDADES, FORMAS_PAGAMENTO, SITUACOES_ENCOMENDA, SITUACOES_VENDA,
} from './atelie'

describe('serviços HTTP do domínio', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mocks.api.mockResolvedValue({ ok: true })
  })

  it.each([
    ['login', () => auth.login('a@b.com', 'senha'), '/api/auth/login', { method: 'POST', body: { email: 'a@b.com', senha: 'senha' } }],
    ['listar produtos', () => produtos.listar({ nome: 'vestido' }), '/api/produtos?nome=vestido', undefined],
    ['buscar produto', () => produtos.buscar(4), '/api/produtos/4', undefined],
    ['criar produto', () => produtos.criar({ nome: 'Saia' }), '/api/produtos', { method: 'POST', body: { nome: 'Saia' } }],
    ['editar produto', () => produtos.editar(4, { nome: 'Saia' }), '/api/produtos/4', { method: 'PUT', body: { nome: 'Saia' } }],
    ['desativar produto', () => produtos.desativar(4), '/api/produtos/4/desativar', { method: 'PATCH' }],
    ['calcular preço sugerido', () => precoSugerido.calcular(4, { margem: 2 }), '/api/produtos/4/preco-sugerido', { method: 'POST', body: { margem: 2 } }],
    ['aplicar preço sugerido', () => precoSugerido.aplicar(4, { preco: 20 }), '/api/produtos/4/aplicar-preco-sugerido', { method: 'POST', body: { preco: 20 } }],
    ['listar categorias', () => categorias.listar(), '/api/categorias', undefined],
    ['buscar categoria', () => categorias.buscar(2), '/api/categorias/2', undefined],
    ['criar categoria', () => categorias.criar('Vestidos'), '/api/categorias', { method: 'POST', body: { nome: 'Vestidos' } }],
    ['editar categoria', () => categorias.editar(2, 'Saias'), '/api/categorias/2', { method: 'PUT', body: { nome: 'Saias' } }],
    ['excluir categoria', () => categorias.excluir(2), '/api/categorias/2', { method: 'DELETE' }],
    ['listar insumos', () => insumos.listar('linha'), '/api/insumos?nome=linha', undefined],
    ['buscar insumo', () => insumos.buscar(3), '/api/insumos/3', undefined],
    ['criar insumo', () => insumos.criar({ nome: 'Linha' }), '/api/insumos', { method: 'POST', body: { nome: 'Linha' } }],
    ['atualizar custo do insumo', () => insumos.atualizarCusto(3, 2.5), '/api/insumos/3/custo', { method: 'PATCH', body: { custoUnitario: 2.5 } }],
    ['listar estoque', () => estoque.listar({ tipo: 'PRODUTO' }), '/api/estoque?tipo=PRODUTO', undefined],
    ['listar estoque baixo', () => estoque.baixo(), '/api/estoque/baixo', undefined],
    ['buscar item do estoque', () => estoque.buscar(5), '/api/estoque/5', undefined],
    ['listar movimentações', () => estoque.movimentacoes(5), '/api/estoque/5/movimentacoes', undefined],
    ['registrar entrada', () => estoque.entrada(5, 2, 'produção'), '/api/estoque/5/entradas', { method: 'POST', body: { quantidade: 2, motivo: 'produção' } }],
    ['registrar entrada com custo', () => estoque.entradaComCusto(5, 2, 'compra', 8), '/api/estoque/5/entradas-com-custo', { method: 'POST', body: { quantidade: 2, motivo: 'compra', custoUnitario: 8 } }],
    ['registrar saída', () => estoque.saida(5, 1, 'uso'), '/api/estoque/5/saidas', { method: 'POST', body: { quantidade: 1, motivo: 'uso' } }],
    ['ajustar estoque', () => estoque.ajustar(5, 8, 'inventário'), '/api/estoque/5/ajustes', { method: 'POST', body: { novaQuantidade: 8, motivo: 'inventário' } }],
    ['abrir venda completa', () => vendas.abrirCompleta({ itens: [] }), '/api/vendas/completa', { method: 'POST', body: { itens: [] } }],
    ['abrir venda com cliente', () => vendas.abrir(7), '/api/vendas', { method: 'POST', body: { clienteId: 7 } }],
    ['abrir venda sem cliente', () => vendas.abrir(), '/api/vendas', { method: 'POST', body: {} }],
    ['listar vendas', () => vendas.listar(), '/api/vendas', undefined],
    ['listar histórico', () => vendas.historico(), '/api/vendas/historico', undefined],
    ['histórico do cliente', () => vendas.historicoDoCliente(7), '/api/vendas/historico/clientes/7', undefined],
    ['buscar venda', () => vendas.buscar(8), '/api/vendas/8', undefined],
    ['adicionar item à venda', () => vendas.adicionarItem(8, 4, 2, 15), '/api/vendas/8/itens', { method: 'POST', body: { produtoId: 4, quantidade: 2, precoUnitario: 15 } }],
    ['remover item da venda', () => vendas.removerItem(8, 9), '/api/vendas/8/itens/9', { method: 'DELETE' }],
    ['aplicar desconto', () => vendas.aplicarDesconto(8, 5), '/api/vendas/8/desconto', { method: 'PUT', body: { valor: 5 } }],
    ['definir pagamento', () => vendas.definirFormaPagamento(8, 'PIX'), '/api/vendas/8/forma-pagamento', { method: 'PUT', body: { formaPagamento: 'PIX' } }],
    ['finalizar venda', () => vendas.finalizar(8), '/api/vendas/8/finalizar', { method: 'POST' }],
    ['cancelar venda', () => vendas.cancelar(8, 'erro'), '/api/vendas/8/cancelar', { method: 'POST', body: { data: '2026-12-01T10:00:00', motivo: 'erro' } }],
    ['obter comprovante', () => vendas.comprovante(8), '/api/vendas/8/comprovante', undefined],
    ['listar clientes', () => clientes.listar(), '/api/clientes', undefined],
    ['buscar cliente', () => clientes.buscar(6), '/api/clientes/6', undefined],
    ['criar cliente', () => clientes.criar({ nome: 'Ana' }), '/api/clientes', { method: 'POST', body: { nome: 'Ana' } }],
    ['editar cliente', () => clientes.editar(6, { nome: 'Ana' }), '/api/clientes/6', { method: 'PUT', body: { nome: 'Ana' } }],
    ['excluir cliente', () => clientes.excluir(6), '/api/clientes/6', { method: 'DELETE' }],
    ['listar encomendas', () => encomendas.listar({ situacao: 'PRONTA' }), '/api/encomendas?situacao=PRONTA', undefined],
    ['buscar encomenda', () => encomendas.buscar(10), '/api/encomendas/10', undefined],
    ['criar encomenda', () => encomendas.criar({ descricao: 'Vestido' }), '/api/encomendas', { method: 'POST', body: { descricao: 'Vestido' } }],
    ['atualizar situação da encomenda', () => encomendas.atualizarSituacao(10, 'PRONTA'), '/api/encomendas/10/situacao', { method: 'PATCH', body: { situacao: 'PRONTA' } }],
    ['editar encomenda', () => encomendas.editar(10, { descricao: 'Saia' }), '/api/encomendas/10', { method: 'PUT', body: { descricao: 'Saia' } }],
    ['relatório de vendas', () => relatorios.vendas('a', 'b'), '/api/relatorios/vendas?inicio=a&fim=b', undefined],
    ['relatório de faturamento', () => relatorios.faturamento('a', 'b'), '/api/relatorios/vendas/faturamento?inicio=a&fim=b&agruparPor=SEMANA', undefined],
    ['produtos mais vendidos', () => relatorios.produtosMaisVendidos('a', 'b'), '/api/relatorios/vendas/produtos-mais-vendidos?inicio=a&fim=b&limite=10', undefined],
    ['listar usuários', () => usuarios.listar(), '/api/usuarios', undefined],
    ['buscar usuário', () => usuarios.buscar(11), '/api/usuarios/11', undefined],
    ['criar usuário', () => usuarios.criar({ nome: 'Bia' }), '/api/usuarios', { method: 'POST', body: { nome: 'Bia' } }],
  ])('mapeia %s para a rota e o payload da API', async (_nome, acao, rota, opcoes) => {
    await acao()
    expect(mocks.api.mock.calls[0]).toEqual(opcoes === undefined ? [rota] : [rota, opcoes])
  })

  it('envia arquivo em multipart/form-data', async () => {
    const arquivo = new File(['foto'], 'peca.png', { type: 'image/png' })
    await fotos.enviar(arquivo)
    const [rota, opcoes] = mocks.api.mock.calls[0]
    expect(rota).toBe('/api/fotos')
    expect(opcoes.method).toBe('POST')
    expect(opcoes.body).toBeInstanceOf(FormData)
    expect(opcoes.body.get('arquivo')).toBe(arquivo)
  })

  it('expõe enums conhecidos e rótulo de situação desconhecida', () => {
    expect(UNIDADES.map((item) => item.value)).toEqual(['UN', 'M', 'G'])
    expect(FORMAS_PAGAMENTO.map((item) => item.value)).toEqual(['PIX', 'DINHEIRO', 'CARTAO', 'OUTROS'])
    expect(SITUACOES_ENCOMENDA).toHaveLength(5)
    expect(SITUACOES_VENDA).toEqual({ EM_ABERTO: 'Em aberto', CONCLUIDA: 'Concluída', CANCELADA: 'Cancelada' })
    expect(situacaoEncomenda('PRONTA').title).toBe('Pronta')
    expect(situacaoEncomenda('NOVA')).toEqual({ value: 'NOVA', title: 'NOVA', cor: 'situacao-neutra' })
  })
})
