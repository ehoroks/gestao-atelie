import { describe, expect, it } from 'vitest'
import { aviso, avisarErro, avisarSucesso, executar } from './aviso'

describe('avisos e execução de operações', () => {
  it('configura mensagens de sucesso e de erro', () => {
    avisarSucesso('Salvo')
    expect(aviso).toMatchObject({ visivel: true, texto: 'Salvo', cor: 'situacao-pronta' })

    avisarErro(new Error('Falha de rede'))
    expect(aviso).toMatchObject({ visivel: true, texto: 'Falha de rede', cor: 'error' })

    avisarErro(null)
    expect(aviso.texto).toBe('Algo deu errado.')
    avisarErro(42)
    expect(aviso.texto).toBe('42')
  })

  it('controla carregamento e avisa ao concluir com sucesso', async () => {
    const carregando = { value: false }
    const resultado = await executar(carregando, async () => ({ id: 2 }), 'Criado')

    expect(resultado).toEqual({ id: 2 })
    expect(carregando.value).toBe(false)
    expect(aviso).toMatchObject({ texto: 'Criado', cor: 'situacao-pronta', visivel: true })
  })

  it('captura erros da operação e sempre encerra o carregamento', async () => {
    const carregando = { value: false }
    const resultado = await executar(carregando, async () => { throw new Error('API indisponível') })

    expect(resultado).toBeUndefined()
    expect(carregando.value).toBe(false)
    expect(aviso).toMatchObject({ texto: 'API indisponível', cor: 'error', visivel: true })
  })
})
