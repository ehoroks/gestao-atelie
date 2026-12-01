<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { encomendas, situacaoEncomenda } from '../services/atelie'
import SeletorCliente from '../components/SeletorCliente.vue'
import { avisarErro, executar } from '../composables/aviso'
import { data as fmtData, moeda, quantidade as fmtQuantidade, paraNumero } from '../utils/formato'

/**
 * Tela "Encomendas - Vestido A" do protótipo.
 *
 * Campos editáveis da encomenda, conforme o protótipo Figma (65:418).
 * Salva por PUT /api/encomendas/{id}; situação possui fluxo próprio de estados.
 * Encomendas entregues/canceladas são somente leitura.
 */
const route = useRoute()
const id = computed(() => route.params.id)

const encomenda = ref(null)
const carregando = ref(true)
const alterando = ref(false)
const salvandoDados = ref(false)
const edicao = ref({ clienteId: null, descricao: '', valor: '', dataPrevistaEntrega: '', observacoes: '' })
const podeEditar = computed(() => encomenda.value && !['ENTREGUE', 'CANCELADA'].includes(encomenda.value.situacao))

/** Transições oferecidas a partir da situação atual. */
const TRANSICOES = {
  REGISTRADA: ['EM_PRODUCAO', 'CANCELADA'],
  EM_PRODUCAO: ['PRONTA', 'CANCELADA'],
  PRONTA: ['ENTREGUE', 'CANCELADA'],
  ENTREGUE: [],
  CANCELADA: [],
}

const acoes = computed(() => {
  const atual = encomenda.value?.situacao
  return (TRANSICOES[atual] ?? []).map((destino) => ({
    destino,
    rotulo:
      {
        EM_PRODUCAO: 'Iniciar produção',
        PRONTA: 'Marcar como pronta',
        ENTREGUE: 'Marcar como entregue',
        CANCELADA: 'Cancelar encomenda',
      }[destino] ?? destino,
    perigo: destino === 'CANCELADA',
  }))
})

async function carregar() {
  carregando.value = true
  try {
    encomenda.value = await encomendas.buscar(id.value)
    preencherEdicao(encomenda.value)
  } catch (erro) {
    avisarErro(erro)
  } finally {
    carregando.value = false
  }
}

function preencherEdicao(dados) {
  edicao.value = {
    clienteId: dados.clienteId,
    descricao: dados.descricao ?? '',
    valor: String(dados.valor ?? ''),
    dataPrevistaEntrega: dados.dataPrevistaEntrega ?? '',
    observacoes: dados.observacoes ?? '',
  }
}

async function salvarDados() {
  const d = edicao.value
  const valor = paraNumero(d.valor)
  if (!d.clienteId) return avisarErro('Escolha uma cliente.')
  if (!d.descricao.trim()) return avisarErro('Preencha a descrição.')
  if (valor === null || valor < 0) return avisarErro('Informe um valor válido.')
  if (!d.dataPrevistaEntrega) return avisarErro('Informe a previsão de entrega.')
  if (d.dataPrevistaEntrega < encomenda.value.dataPedido) {
    return avisarErro('A previsão não pode ser anterior à data do pedido.')
  }
  const alterada = await executar(salvandoDados, () => encomendas.editar(id.value, {
    clienteId: d.clienteId,
    descricao: d.descricao.trim(),
    valor,
    dataPrevistaEntrega: d.dataPrevistaEntrega,
    observacoes: d.observacoes.trim() || null,
  }), 'Encomenda atualizada.')
  if (alterada) {
    encomenda.value = alterada
    preencherEdicao(alterada)
  }
}

async function alterar(destino) {
  const atualizada = await executar(
    alterando,
    () => encomendas.atualizarSituacao(id.value, destino),
    'Situação atualizada.',
  )
  if (atualizada) encomenda.value = atualizada
}

onMounted(carregar)
</script>

<template>
  <div v-if="!carregando && encomenda" class="d-flex flex-column ga-4">
    <div>
      <div
        class="text-body-2 font-weight-medium"
        :style="`color: rgb(var(--v-theme-${situacaoEncomenda(encomenda.situacao).cor}))`"
      >
        {{ situacaoEncomenda(encomenda.situacao).title }}
      </div>
      <h2 class="subtitulo-secao mt-1">
        {{ encomenda.produtoNome || encomenda.descricao }}
      </h2>
    </div>

    <!-- Campos da tela Figma "Encomendas - Edição do Vestido A". -->
    <v-card variant="outlined" rounded="lg">
      <v-card-text class="d-flex flex-column ga-3">
        <template v-if="podeEditar">
          <SeletorCliente v-model="edicao.clienteId" obrigatorio />
          <v-text-field :model-value="situacaoEncomenda(encomenda.situacao).title" label="Situação" readonly variant="filled" />
          <v-text-field v-model="edicao.dataPrevistaEntrega" label="Previsão de entrega *" type="date" />
          <v-text-field v-model="edicao.valor" label="Valor (R$) *" inputmode="decimal" prefix="R$" />
          <v-textarea v-model="edicao.descricao" label="Descrição *" rows="2" maxlength="500" />
          <v-textarea v-model="edicao.observacoes" label="Observações" rows="2" maxlength="1000" />
        </template>
        <template v-else>
          <v-list-item title="Cliente" :subtitle="encomenda.clienteNome ?? '—'" />
          <v-list-item title="Situação" :subtitle="situacaoEncomenda(encomenda.situacao).title" />
          <v-list-item title="Previsão de entrega" :subtitle="fmtData(encomenda.dataPrevistaEntrega)" />
          <v-list-item title="Valor" :subtitle="moeda(encomenda.valor)" />
          <v-list-item title="Descrição" :subtitle="encomenda.descricao || '—'" />
          <v-list-item title="Observações" :subtitle="encomenda.observacoes || '—'" />
        </template>
        <div class="texto-auxiliar">Pedido registrado em {{ fmtData(encomenda.dataPedido) }}.</div>
      </v-card-text>
    </v-card>

    <div v-if="encomenda.insumos?.length">
      <h2 class="subtitulo-secao mb-2">Materiais</h2>
      <v-card variant="outlined" rounded="lg">
        <v-list class="bg-transparent">
          <v-list-item
            v-for="material in encomenda.insumos"
            :key="material.insumoId"
            :title="material.nome"
            :subtitle="fmtQuantidade(material.quantidade, null)"
          />
        </v-list>
      </v-card>
      <p class="texto-auxiliar mt-2">
        {{
          encomenda.insumosConsumidos
            ? 'Materiais já baixados do estoque.'
            : 'Materiais ainda não baixados do estoque.'
        }}
      </p>
    </div>

    <div v-if="acoes.length">
      <h2 class="subtitulo-secao mb-3">Alterar situação</h2>
      <div class="d-flex flex-wrap ga-3">
        <v-btn
          v-for="acao in acoes"
          :key="acao.destino"
          :color="acao.perigo ? 'error' : 'primary'"
          variant="tonal"
          class="flex-grow-1"
          :loading="alterando"
          @click="alterar(acao.destino)"
        >
          {{ acao.rotulo }}
        </v-btn>
      </div>
    </div>

    <v-alert v-else type="info" variant="tonal" rounded="lg" density="comfortable">
      Esta encomenda está {{ situacaoEncomenda(encomenda.situacao).title.toLowerCase() }} e não
      aceita mais mudanças de situação.
    </v-alert>

    <v-btn v-if="podeEditar" color="primary" variant="flat"
      :loading="salvandoDados" block @click="salvarDados">Salvar alterações</v-btn>

    <p class="texto-auxiliar">Alterações de situação seguem as regras de produção e estoque.</p>
  </div>

  <v-skeleton-loader v-else type="article, actions" />
</template>
