import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import CartaoResumo from './CartaoResumo.vue'
import EstadoVazio from './EstadoVazio.vue'
import ItemLista from './ItemLista.vue'

const mocks = vi.hoisted(() => ({ listar: vi.fn(), criar: vi.fn(), erro: vi.fn(), executar: vi.fn() }))
vi.mock('../services/atelie', () => ({ clientes: { listar: mocks.listar, criar: mocks.criar } }))
vi.mock('../composables/aviso', () => ({
  avisarErro: mocks.erro,
  executar: mocks.executar,
}))

import SeletorCliente from './SeletorCliente.vue'

const renderStubs = {
  VIcon: { props: ['icon'], template: '<i>{{ icon }}<slot /></i>' },
  VAvatar: { template: '<span><slot /></span>' },
  VAutocomplete: { props: ['label', 'items'], template: '<div><label>{{ label }}</label><span>{{ items.length }}</span></div>' },
  VBtn: { props: ['ariaLabel'], emits: ['click'], template: '<button :aria-label="ariaLabel" @click="$emit(\'click\')"><slot /></button>' },
  VDialog: { props: ['modelValue'], template: '<div v-if="modelValue"><slot /></div>' },
  VTextField: {
    props: ['label', 'modelValue'],
    emits: ['update:modelValue'],
    template: '<label>{{ label }}<input :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" /></label>',
  },
  VSpacer: { template: '<span />' },
  VCardTitle: { template: '<h2><slot /></h2>' },
  VCardText: { template: '<div><slot /></div>' },
  VCardActions: { template: '<div><slot /></div>' },
}

describe('componentes compartilhados', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mocks.listar.mockResolvedValue([])
    mocks.criar.mockResolvedValue({ id: 9, nome: 'Ana' })
    mocks.executar.mockImplementation(async (_estado, operacao) => operacao())
  })

  it('apresenta cartões padrão, destacados e no estilo do protótipo', () => {
    const padrao = mount(CartaoResumo, { props: { rotulo: 'Vendas', valor: 8 }, global: { stubs: renderStubs } })
    expect(padrao.text()).toContain('Vendas')
    expect(padrao.find('v-sheet').attributes('color')).toBe('secondary-container')

    const destaque = mount(CartaoResumo, { props: { rotulo: 'Total', valor: 'R$ 8', destaque: true }, global: { stubs: renderStubs } })
    expect(destaque.find('v-sheet').attributes('color')).toBe('primary-container')

    const figma = mount(CartaoResumo, { props: { rotulo: 'Resumo', valor: 3, figma: true }, global: { stubs: renderStubs } })
    expect(figma.find('v-sheet').attributes('color')).toBe('#EDE3FA')
    expect(figma.find('v-sheet').classes()).toContain('figma-cartao-indicador')
  })

  it('exibe estado vazio com ícone padrão, descrição opcional e ação em slot', () => {
    const wrapper = mount(EstadoVazio, {
      props: { titulo: 'Sem peças', descricao: 'Cadastre uma peça' },
      slots: { default: '<button>Adicionar</button>' },
      global: { stubs: renderStubs },
    })
    expect(wrapper.text()).toContain('mdi-tray-arrow-down')
    expect(wrapper.text()).toContain('Cadastre uma peça')
    expect(wrapper.text()).toContain('Adicionar')

    const semDescricao = mount(EstadoVazio, { props: { titulo: 'Vazio', icone: 'mdi-box' }, global: { stubs: renderStubs } })
    expect(semDescricao.text()).toContain('mdi-box')
    expect(semDescricao.text()).not.toContain('Cadastre uma peça')
  })

  it('mostra item com inicial, alerta, imagem e conteúdo opcional', () => {
    const wrapper = mount(ItemLista, {
      props: { titulo: '  vestido  ', subtitulo: 'Azul', alerta: true },
      slots: { abaixo: '<small>3 unidades</small>', fim: '<button>Editar</button>' },
      global: { stubs: renderStubs },
    })
    expect(wrapper.text()).toContain('V')
    expect(wrapper.text()).toContain('Azul')
    expect(wrapper.text()).toContain('3 unidades')
    expect(wrapper.text()).toContain('Editar')
    expect(wrapper.find('v-card').classes()).toContain('alerta')

    const comFoto = mount(ItemLista, { props: { titulo: 'Saia', foto: '/foto.png', clicavel: true }, global: { stubs: renderStubs } })
    expect(comFoto.find('.miniatura').attributes('style')).toContain('/foto.png')
    expect(comFoto.find('.miniatura').find('i').exists()).toBe(false)
    expect(comFoto.find('v-card').attributes('link')).toBe('true')
  })

  it('carrega clientes, exige nome e telefone e seleciona cliente criado', async () => {
    const wrapper = mount(SeletorCliente, { props: { modelValue: null, obrigatorio: true }, global: { stubs: renderStubs } })
    await flushPromises()
    expect(mocks.listar).toHaveBeenCalledOnce()
    expect(wrapper.text()).toContain('Cliente *')

    await wrapper.get('button[aria-label="Adicionar cliente"]').trigger('click')
    await wrapper.findAll('input')[0].setValue('Ana')
    await wrapper.findAll('input')[1].setValue('555-0100')
    await wrapper.findAll('input')[2].setValue('ana@example.com')
    await wrapper.findAll('button').find((button) => button.text() === 'Adicionar').trigger('click')
    await flushPromises()

    expect(mocks.criar).toHaveBeenCalledWith({ nome: 'Ana', telefone: '555-0100', email: 'ana@example.com' })
    expect(wrapper.emitted('update:modelValue')[0]).toEqual([9])
  })

  it('mostra erro para dados obrigatórios ausentes e falha ao carregar clientes', async () => {
    mocks.listar.mockRejectedValueOnce(new Error('offline'))
    const wrapper = mount(SeletorCliente, { global: { stubs: renderStubs } })
    await flushPromises()
    expect(mocks.erro).toHaveBeenCalledWith(expect.objectContaining({ message: 'offline' }))

    await wrapper.get('button[aria-label="Adicionar cliente"]').trigger('click')
    await wrapper.findAll('button').find((button) => button.text() === 'Adicionar').trigger('click')
    expect(mocks.erro).toHaveBeenCalledWith('Informe ao menos o nome e o telefone.')
  })
})
