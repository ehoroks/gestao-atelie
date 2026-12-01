import { beforeEach, describe, expect, it, vi } from 'vitest'

describe('cliente HTTP da API', () => {
  beforeEach(() => {
    sessionStorage.clear()
    vi.resetModules()
    vi.stubGlobal('fetch', vi.fn())
  })

  it('envia JSON e o token da sessão em uma requisição autenticada', async () => {
    sessionStorage.setItem('atelie.token', 'jwt-de-teste')
    fetch.mockResolvedValue(new Response(JSON.stringify({ id: 3 }), {
      status: 201,
      headers: { 'content-type': 'application/json' },
    }))
    const { api } = await import('./api')

    await expect(api('/api/produtos', {
      method: 'POST',
      body: { nome: 'Vestido' },
    })).resolves.toEqual({ id: 3 })

    expect(fetch).toHaveBeenCalledWith('/api/produtos', expect.objectContaining({
      method: 'POST',
      headers: {
        Authorization: 'Bearer jwt-de-teste',
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ nome: 'Vestido' }),
    }))
  })

  it('preserva o Content-Type automático no upload de arquivo', async () => {
    const arquivo = new FormData()
    arquivo.append('arquivo', new Blob(['foto']), 'peca.png')
    fetch.mockResolvedValue(new Response('ok', { status: 200 }))
    const { api } = await import('./api')

    await api('/api/fotos', { method: 'POST', body: arquivo })

    expect(fetch.mock.calls[0][1].headers).not.toHaveProperty('Content-Type')
    expect(fetch.mock.calls[0][1].body).toBe(arquivo)
  })

  it('retorna null para resposta sem conteúdo', async () => {
    fetch.mockResolvedValue(new Response(null, { status: 204 }))
    const { api } = await import('./api')

    await expect(api('/api/produtos')).resolves.toBeNull()
  })

  it('encerra a sessão e emite evento quando a API responde 401', async () => {
    sessionStorage.setItem('atelie.token', 'expirado')
    sessionStorage.setItem('atelie.usuario', JSON.stringify({ nome: 'Cirinha' }))
    fetch.mockResolvedValue(new Response(JSON.stringify({ mensagem: 'Sessão expirada' }), {
      status: 401,
      headers: { 'content-type': 'application/json' },
    }))
    const evento = vi.fn()
    window.addEventListener('atelie:sessao-expirada', evento)
    const { api } = await import('./api')

    await expect(api('/api/produtos')).rejects.toThrow('Sessão expirada')

    expect(sessionStorage.getItem('atelie.token')).toBeNull()
    expect(evento).toHaveBeenCalledOnce()
    window.removeEventListener('atelie:sessao-expirada', evento)
  })

  it('não encerra uma sessão existente por erro de credenciais no login', async () => {
    sessionStorage.setItem('atelie.token', 'token-atual')
    fetch.mockResolvedValue(new Response(JSON.stringify({ mensagem: 'Credenciais inválidas' }), {
      status: 401,
      headers: { 'content-type': 'application/json' },
    }))
    const { api } = await import('./api')

    await expect(api('/api/auth/login', { method: 'POST', body: {} }))
      .rejects.toThrow('Credenciais inválidas')

    expect(sessionStorage.getItem('atelie.token')).toBe('token-atual')
  })

  it('traduz falha de rede em mensagem amigável', async () => {
    fetch.mockRejectedValue(new TypeError('Failed to fetch'))
    const { api } = await import('./api')

    await expect(api('/api/produtos'))
      .rejects.toThrow('Não foi possível conectar à API.')
  })
})
