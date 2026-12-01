import { mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import LoginView from './LoginView.vue'

const mocks = vi.hoisted(() => ({
  login: vi.fn(),
  salvarSessao: vi.fn(),
  avisarErro: vi.fn(),
  push: vi.fn(),
  route: { query: {} },
}))

vi.mock('vue-router', () => ({
  useRoute: () => mocks.route,
  useRouter: () => ({ push: mocks.push }),
}))
vi.mock('../services/atelie', () => ({ auth: { login: mocks.login } }))
vi.mock('../auth', () => ({ salvarSessao: mocks.salvarSessao }))
vi.mock('../composables/aviso', () => ({ avisarErro: mocks.avisarErro }))

const stubs = {
  VForm: {
    template: '<form @submit="$emit(\'submit\', $event)"><slot /></form>',
  },
  VTextField: {
    props: ['modelValue', 'label', 'type', 'errorMessages'],
    emits: ['update:modelValue'],
    template: `<label>{{ label }}
      <input :aria-label="label" :type="type || 'text'" :value="modelValue"
        @input="$emit('update:modelValue', $event.target.value)">
      <span v-for="message in errorMessages" :key="message">{{ message }}</span>
    </label>`,
  },
  VBtn: { template: '<button type="submit"><slot /></button>' },
}

function renderLogin() {
  return mount(LoginView, { global: { stubs } })
}

describe('tela de login', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mocks.route.query = {}
  })

  it('exibe validação quando e-mail ou senha não são preenchidos', async () => {
    const wrapper = renderLogin()

    await wrapper.find('form').trigger('submit')

    expect(wrapper.text()).toContain('Preencha o e-mail e a senha.')
    expect(mocks.login).not.toHaveBeenCalled()
  })

  it('autentica, salva a sessão e encaminha para o destino solicitado', async () => {
    mocks.route.query = { destino: '/estoque' }
    mocks.login.mockResolvedValue({
      token: 'jwt-de-teste',
      usuario: { id: 7, nome: 'Cirinha', perfil: 'ADMIN' },
    })
    const wrapper = renderLogin()

    await wrapper.get('input[aria-label="E-mail"]').setValue('  admin@atelie.local  ')
    await wrapper.get('input[aria-label="Senha"]').setValue('senha-de-teste')
    await wrapper.find('form').trigger('submit')

    expect(mocks.login).toHaveBeenCalledWith('admin@atelie.local', 'senha-de-teste')
    expect(mocks.salvarSessao).toHaveBeenCalledWith({
      token: 'jwt-de-teste',
      usuario: { id: 7, nome: 'Cirinha', perfil: 'ADMIN' },
    })
    expect(mocks.push).toHaveBeenCalledWith('/estoque')
  })

  it('mostra erro de autenticação e mantém a tela aberta', async () => {
    mocks.login.mockRejectedValue(new Error('Credenciais inválidas.'))
    const wrapper = renderLogin()
    await wrapper.get('input[aria-label="E-mail"]').setValue('admin@atelie.local')
    await wrapper.get('input[aria-label="Senha"]').setValue('senha-incorreta')

    await wrapper.find('form').trigger('submit')

    expect(wrapper.text()).toContain('Credenciais inválidas.')
    expect(mocks.avisarErro).toHaveBeenCalledWith(expect.objectContaining({
      message: 'Credenciais inválidas.',
    }))
    expect(mocks.push).not.toHaveBeenCalled()
  })
})
