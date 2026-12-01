import { beforeEach, describe, expect, it, vi } from 'vitest'

describe('sessão de autenticação', () => {
  beforeEach(() => {
    sessionStorage.clear()
    vi.resetModules()
  })

  it('persiste token e usuário na sessão atual', async () => {
    const auth = await import('./auth')
    const usuario = { id: 7, nome: 'Cirinha', perfil: 'ADMIN' }

    auth.salvarSessao({ token: 'jwt-de-teste', usuario })

    expect(auth.tokenAtual()).toBe('jwt-de-teste')
    expect(auth.usuarioAtual.value).toEqual(usuario)
    expect(JSON.parse(sessionStorage.getItem('atelie.usuario'))).toEqual(usuario)
  })

  it('limpa as credenciais e o usuário ao encerrar a sessão', async () => {
    const auth = await import('./auth')
    auth.salvarSessao({ token: 'jwt-de-teste', usuario: { nome: 'Cirinha' } })

    auth.limparSessao()

    expect(auth.tokenAtual()).toBe('')
    expect(auth.usuarioAtual.value).toBeNull()
    expect(sessionStorage.getItem('atelie.usuario')).toBeNull()
  })
})
