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

  it('expõe erros de validação por campo e respostas de texto', async () => {
    fetch.mockResolvedValue(new Response(JSON.stringify({ campos: { nome: 'obrigatório', email: 'inválido' } }), {
      status: 400,
      headers: { 'content-type': 'application/json' },
    }))
    const { api } = await import('./api')
    await expect(api('/api/clientes', { method: 'POST', body: {} }))
      .rejects.toThrow('nome: obrigatório • email: inválido')

    fetch.mockResolvedValue(new Response('Falha no serviço', { status: 502 }))
    await expect(api('/api/relatorios')).rejects.toThrow('Erro HTTP 502')
  })

  it('aceita mensagem alternativa de erro e resposta JSON bem-sucedida', async () => {
    fetch.mockResolvedValue(new Response(JSON.stringify({ message: 'Falha de negócio' }), {
      status: 409,
      headers: { 'content-type': 'application/json' },
    }))
    const { api } = await import('./api')
    await expect(api('/api/vendas')).rejects.toThrow('Falha de negócio')

    fetch.mockResolvedValue(new Response(JSON.stringify({ ok: true }), {
      status: 200,
      headers: { 'content-type': 'application/json; charset=utf-8' },
    }))
    await expect(api('/api/health')).resolves.toEqual({ ok: true })
  })

  it('serializa parâmetros de consulta e omite valores vazios', async () => {
    const { query } = await import('./api')
    expect(query({ inicio: '2026-01-01', fim: '', limite: 10, ausente: null, indefinido: undefined }))
      .toBe('?inicio=2026-01-01&limite=10')
    expect(query({ vazio: '  ' })).toBe('')
    expect(query({})).toBe('')
  })
})
