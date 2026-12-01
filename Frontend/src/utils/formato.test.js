import { describe, expect, it, vi } from 'vitest'
import {
  data,
  dataHora,
  agoraLocalISO,
  hojeISO,
  inicioDoMesISO,
  iniciais,
  moeda,
  paraNumero,
  quantidade,
} from './formato'

describe('formatadores do sistema', () => {
  it('formata valores em reais e trata números inválidos', () => {
    expect(moeda(1234.5).replace('\u00a0', ' ')).toBe('R$ 1.234,50')
    expect(moeda('invalido')).toBe('—')
  })

  it('formata datas sem deslocar o dia por causa do fuso', () => {
    expect(data('2026-12-01')).toBe('01/12/2026')
    expect(data(null)).toBe('—')
    expect(data('data inválida')).toBe('—')
  })

  it('formata data e hora ou mostra marcador vazio', () => {
    expect(dataHora('2026-12-01T12:30:00')).toContain('01/12/2026')
    expect(dataHora('')).toBe('—')
    expect(dataHora('inválida')).toBe('—')
  })

  it.each([
    ['1.234,56', 1234.56],
    ['1234.56', 1234.56],
    ['R$ 45,90', 45.9],
    ['', null],
    ['abc', null],
  ])('converte o valor %s para número', (entrada, esperado) => {
    expect(paraNumero(entrada)).toBe(esperado)
  })

  it('formata quantidades com a unidade de medida', () => {
    expect(quantidade(1.5, 'M')).toBe('1,5 m')
    expect(quantidade(2, 'UN')).toBe('2')
    expect(quantidade('x', 'G')).toBe('—')
  })

  it('obtém a inicial do nome e trata valores vazios', () => {
    expect(iniciais('cirinha')).toBe('C')
    expect(iniciais('   ')).toBe('?')
    expect(iniciais(null)).toBe('?')
  })

  it('normaliza datas locais e conserva ISO em formatos de calendário', () => {
    const agora = new Date(2026, 11, 1, 9, 8, 7)
    vi.useFakeTimers()
    vi.setSystemTime(agora)

    expect(hojeISO()).toBe('2026-12-01')
    expect(inicioDoMesISO()).toBe('2026-12-01')
    expect(agoraLocalISO()).toBe('2026-12-01T09:08:07')

    vi.useRealTimers()
  })

  it('trata valores nulos, numéricos e unidades desconhecidas', () => {
    expect(paraNumero(null)).toBeNull()
    expect(paraNumero(12.5)).toBe(12.5)
    expect(paraNumero('---')).toBeNull()
    expect(quantidade(1.23456, 'OUTRA')).toBe('1,235')
    expect(moeda(Infinity)).toBe('—')
  })
})
