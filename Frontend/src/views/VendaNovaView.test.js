import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import VendaNovaView from './VendaNovaView.vue'

const mocks = vi.hoisted(() => ({
  listarProdutos: vi.fn(),
  abrirCompleta: vi.fn(),
  avisarErro: vi.fn(),
  push: vi.fn(),
}))

vi.mock('vue-router', () => ({ useRouter: () => ({ push: mocks.push }) }))
vi.mock('../services/atelie', () => ({
  produtos: { listar: mocks.listarProdutos },
  vendas: { abrirCompleta: mocks.abrirCompleta },
  FORMAS_PAGAMENTO: [{ value: 'PIX', title: 'PIX' }],
}))
vi.mock('../composables/aviso', () => ({
  avisarErro: mocks.avisarErro,
  executar: async (estado, operacao) => {
    estado.value = true
    try {
      return await operacao()
    } catch (erro) {
      mocks.avisarErro(erro)
      return undefined
    } finally {
      estado.value = false
    }
  },
}))
vi.mock('../components/SeletorCliente.vue', () => ({
  default: { template: '<div data-testid="seletor-cliente" />' },
}))
vi.mock('../components/ItemLista.vue', () => ({
  default: {
    name: 'ItemLista',
    props: ['titulo', 'subtitulo'],
    template: '<div><span>{{ titulo }}</span><span>{{ subtitulo }}</span><slot name="fim" /></div>',
  },
}))
vi.mock('../components/CartaoResumo.vue', () => ({
  default: {
    name: 'CartaoResumo',
    props: ['rotulo', 'valor'],
    template: '<div>{{ rotulo }}: {{ valor }}</div>',
  },
}))

const stubs = {
  VBtn: {
    props: ['disabled', 'type'],
    emits: ['click'],
    template: '<button :disabled="disabled" :type="type || \'button\'" @click="$emit(\'click\', $event)"><slot /></button>',
  },
  VTextField: {
    props: ['modelValue', 'label', 'prefix', 'inputmode', 'readonly'],
    emits: ['update:modelValue'],
    template: '<label>{{ label }}<input :aria-label="label" :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)"></label>',
  },
  VSelect: {
    name: 'VSelect',
    props: ['modelValue', 'label'],
    emits: ['update:modelValue'],
    template: '<button type="button" :aria-label="label" @click="$emit(\'update:modelValue\', \'PIX\')">{{ label }}: {{ modelValue }}</button>',
  },
  VDialog: {
    props: ['modelValue'],
    template: '<div v-if="modelValue"><slot /></div>',
  },
  VListItem: {
    name: 'VListItem',
    props: ['title', 'subtitle', 'disabled'],
    emits: ['click'],
    template: '<button :disabled="disabled" @click="$emit(\'click\')">{{ title }} {{ subtitle }}<slot /></button>',
  },
  VRow: { template: '<div><slot /></div>' },
  VCol: { template: '<div><slot /></div>' },
  VSheet: { template: '<div><slot /></div>' },
  VIcon: { template: '<span><slot /></span>' },
  VCard: { template: '<div><slot /></div>' },
  VCardTitle: { template: '<div><slot /></div>' },
  VCardText: { template: '<div><slot /></div>' },
  VCardActions: { template: '<div><slot /></div>' },
  VList: { template: '<div><slot /></div>' },
  VSkeletonLoader: { template: '<div />' },
  VAvatar: { template: '<div><slot /></div>' },
  VSpacer: { template: '<span />' },
}

function renderVenda() {
  return mount(VendaNovaView, { global: { stubs } })
}

async function adicionarProduto(wrapper, quantidade = '1') {
  const botaoAbrir = wrapper.findAll('button').find((botao) => botao.text() === 'Adicionar produto')
  await botaoAbrir.trigger('click')
  await flushPromises()
  await wrapper.findComponent({ name: 'VListItem' }).trigger('click')
  await wrapper.get('input[aria-label="Quantidade *"]').setValue(quantidade)
  await wrapper.findAll('button').find((botao) => botao.text() === 'Adicionar').trigger('click')
  await flushPromises()
}

describe('fluxo de nova venda', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mocks.listarProdutos.mockResolvedValue([
      { id: 12, nome: 'Vestido floral', preco: 80, quantidade: 3, unidadeMedida: 'UN' },
    ])
    mocks.abrirCompleta.mockResolvedValue({ id: 42 })
  })

  it('não adiciona quantidade maior que o estoque disponível', async () => {
    const wrapper = renderVenda()

    await adicionarProduto(wrapper, '4')

    expect(mocks.avisarErro).toHaveBeenCalledWith(
      'Estoque insuficiente: há 3 disponível.',
    )
    expect(wrapper.findComponent({ name: 'ItemLista' }).exists()).toBe(false)
  })

  it('monta a venda, calcula os valores e encaminha após salvar', async () => {
    const wrapper = renderVenda()

    await adicionarProduto(wrapper, '2')
    expect(wrapper.text().replace(/\u00a0/g, ' ')).toContain('Subtotal: R$ 160,00')

    await wrapper.findComponent({ name: 'VSelect' }).vm.$emit('update:modelValue', 'PIX')
    await wrapper.findAll('button').find((botao) => botao.text() === 'Continuar').trigger('click')
    await flushPromises()

    expect(mocks.abrirCompleta).toHaveBeenCalledWith({
      clienteId: null,
      itens: [{ produtoId: 12, quantidade: 2 }],
      desconto: 0,
      formaPagamento: 'PIX',
    })
    expect(mocks.push).toHaveBeenCalledWith({
      name: 'venda-finalizar',
      params: { id: 42 },
    })
  })
})
