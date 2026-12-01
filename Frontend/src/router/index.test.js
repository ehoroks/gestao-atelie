import { beforeEach, describe, expect, it } from 'vitest'
import router from './index'
import { limparSessao, salvarSessao } from '../auth'

describe('rotas e autorização do frontend', () => {
  beforeEach(async () => {
    limparSessao()
    await router.push('/login')
  })

  it('envia pessoa sem sessão ao login e preserva o destino solicitado', async () => {
    await router.push('/estoque/12/entrada')
    expect(router.currentRoute.value.name).toBe('login')
    expect(router.currentRoute.value.query.destino).toBe('/estoque/12/entrada')
  })

  it('permite navegação autenticada e encaminha login para início', async () => {
    salvarSessao({ token: 'token-valido', usuario: { nome: 'Cirinha', perfil: 'ATENDENTE' } })
    await router.push('/vendas/nova')
    expect(router.currentRoute.value.name).toBe('venda-nova')
    expect(router.currentRoute.value.meta.secao).toBe('vendas')

    await router.push('/login')
    expect(router.currentRoute.value.name).toBe('inicio')
  })

  it('restringe relatórios ao perfil ADMIN e mapeia rotas principais', async () => {
    salvarSessao({ token: 'token-atendente', usuario: { nome: 'Atendente', perfil: 'ATENDENTE' } })
    await router.push('/relatorios')
    expect(router.currentRoute.value.name).toBe('inicio')

    salvarSessao({ token: 'token-admin', usuario: { nome: 'Cirinha', perfil: 'ADMIN' } })
    await router.push('/relatorios')
    expect(router.currentRoute.value.name).toBe('relatorios')
    expect(router.currentRoute.value.meta.perfil).toBe('ADMIN')

    const nomes = router.getRoutes().map((rota) => rota.name).filter(Boolean)
    expect(nomes).toContain('estoque')
    expect(nomes).toContain('produto-novo')
    expect(nomes).toContain('encomenda-detalhe')
    expect(router.resolve('/rota-inexistente').matched.at(-1).redirect).toBe('/')
  })
})
