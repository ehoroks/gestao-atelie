<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import CartaoResumo from '../components/CartaoResumo.vue'
import { insumos, precoSugerido, produtos } from '../services/atelie'
import { avisarErro, executar } from '../composables/aviso'
import { moeda, paraNumero, quantidade as fmtQuantidade } from '../utils/formato'

/**
 * Tela "Preço sugerido" do protótipo (RF29).
 *
 * A regra saiu da tela e passou a viver no backend: POST
 * /api/produtos/{id}/preco-sugerido usa a mesma ComposicaoPreco do domínio.
 * Aqui só montamos o payload e mostramos o resultado. "Margem" é acréscimo
 * sobre o custo (markup), não percentual do preço final.
 */
const catalogo = ref([])
const listaInsumos = ref([])
const carregando = ref(true)
const calculando = ref(false)
const aplicando = ref(false)
const resultado = ref(null)

const produtoId = ref(null)
const materiais = ref([])
const materialEscolhido = ref(null)
const qtdMaterial = ref('')
const custosIndiretos = ref('10')
const margemLucro = ref('60')
const precoAjustado = ref('')

let sequencia = 0
let temporizador

const produtoSelecionado = computed(() =>
  catalogo.value.find((p) => p.id === produtoId.value) ?? null,
)

const custoMateriais = computed(() =>
  materiais.value.reduce((soma, m) => soma + Number(m.custoUnitario) * m.quantidade, 0),
)

const precoFinal = computed(() => resultado.value?.precoFinal ?? null)

function corpo() {
  if (!produtoId.value || !materiais.value.length) return null
  const ajuste = paraNumero(precoAjustado.value)
  const indiretos = paraNumero(custosIndiretos.value)
  const lucro = paraNumero(margemLucro.value)
  if (indiretos === null || indiretos < 0 || lucro === null || lucro < 0) return null
  if (precoAjustado.value.trim() && (ajuste === null || ajuste < 0)) return null
  return {
    materiais: materiais.value.map((m) => ({ insumoId: m.insumoId, quantidade: m.quantidade })),
    custosIndiretos: indiretos,
    margemLucro: lucro,
    precoAjustado: ajuste === null ? null : ajuste,
  }
}

async function recalcular() {
  const dados = corpo()
  const atual = ++sequencia
  if (!dados) {
    resultado.value = null
    calculando.value = false
    return
  }

  calculando.value = true
  try {
    const resposta = await precoSugerido.calcular(produtoId.value, dados)
    // Descarta respostas antigas: a proprietária pode mudar os campos rápido.
    if (atual === sequencia) resultado.value = resposta
  } catch (erro) {
    if (atual === sequencia) {
      resultado.value = null
      avisarErro(erro)
    }
  } finally {
    if (atual === sequencia) calculando.value = false
  }
}

function agendarCalculo() {
  resultado.value = null
  clearTimeout(temporizador)
  temporizador = setTimeout(recalcular, 250)
}

async function carregar() {
  carregando.value = true
  try {
    const [p, i] = await Promise.all([produtos.listar({ ativo: true }), insumos.listar()])
    catalogo.value = p
    listaInsumos.value = i
  } catch (erro) {
    avisarErro(erro)
  } finally {
    carregando.value = false
  }
}

function adicionarMaterial() {
  const qtd = paraNumero(qtdMaterial.value)
  if (!materialEscolhido.value) return avisarErro('Escolha um material.')
  if (qtd === null || qtd <= 0) return avisarErro('Informe uma quantidade maior que zero.')

  const insumo = listaInsumos.value.find((i) => i.id === materialEscolhido.value)
  if (materiais.value.some((m) => m.insumoId === insumo.id)) {
    return avisarErro('Material ja incluido. Remova-o antes de alterar a quantidade.')
  }
  materiais.value.push({
    insumoId: insumo.id,
    nome: insumo.nome,
    unidadeMedida: insumo.unidadeMedida,
    custoUnitario: insumo.custoUnitario,
    quantidade: qtd,
  })
  materialEscolhido.value = null
  qtdMaterial.value = ''
}

async function aplicarAoProduto() {
  if (!produtoSelecionado.value) return avisarErro('Escolha a peça primeiro.')
  if (!resultado.value) return avisarErro('Adicione ao menos um material.')

  const p = produtoSelecionado.value
  const dados = corpo()
  if (!dados) return avisarErro('Confira os materiais e os percentuais informados.')
  const atualizado = await executar(
    aplicando,
    () => precoSugerido.aplicar(p.id, dados),
    `Preco de ${p.nome} atualizado pelo servidor.`,
  )
  if (atualizado) {
    catalogo.value = catalogo.value.map((item) => (item.id === p.id ? atualizado : item))
  }
}

// Evita reaproveitar a composicao de uma peca para outra peca.
watch(produtoId, () => {
  materiais.value = []
  precoAjustado.value = ''
  materialEscolhido.value = null
  qtdMaterial.value = ''
}, { flush: 'sync' })
watch([produtoId, materiais, custosIndiretos, margemLucro, precoAjustado], agendarCalculo, { deep: true })
onMounted(carregar)
</script>

<template>
  <div class="d-flex flex-column ga-4">
    <h2 class="subtitulo-secao">Composição da peça</h2>

    <v-select
      v-model="produtoId"
      :items="catalogo"
      item-title="nome"
      item-value="id"
      label="Peça"
      :loading="carregando"
      clearable
      no-data-text="Nenhuma peça cadastrada"
    />

    <div v-if="produtoSelecionado" class="texto-auxiliar">
      Preço atual: <strong>{{ moeda(produtoSelecionado.preco) }}</strong>
    </div>

    <v-card
      v-for="(material, indice) in materiais"
      :key="indice"
      variant="outlined"
      rounded="lg"
    >
      <v-card-text class="d-flex align-center justify-space-between ga-2 py-3">
        <div>
          <div class="text-body-1 font-weight-medium">{{ material.nome }}</div>
          <div class="text-body-2 text-medium-emphasis">
            {{ fmtQuantidade(material.quantidade, material.unidadeMedida) }} ×
            {{ moeda(material.custoUnitario) }}
          </div>
        </div>
        <div class="d-flex align-center ga-1">
          <span class="text-body-1">
            {{ moeda(material.quantidade * Number(material.custoUnitario)) }}
          </span>
          <v-btn
            icon="mdi-close"
            variant="text"
            size="small"
            aria-label="Remover material"
            @click="materiais.splice(indice, 1)"
          />
        </div>
      </v-card-text>
    </v-card>

    <!-- Em uma linha só, o rótulo "Adicionar material" era truncado no
         celular. O seletor ganhou a largura inteira. -->
    <v-autocomplete
      v-model="materialEscolhido"
      :items="listaInsumos"
      item-title="nome"
      item-value="id"
      label="Adicionar material"
      no-data-text="Nenhum material cadastrado"
    />
    <div class="d-flex ga-2 align-start">
      <v-text-field
        v-model="qtdMaterial"
        label="Quantidade"
        inputmode="decimal"
        class="flex-grow-1"
      />
      <v-btn
        icon="mdi-plus"
        variant="tonal"
        color="primary"
        :height="56"
        :width="56"
        rounded="lg"
        aria-label="Adicionar material"
        @click="adicionarMaterial"
      />
    </div>

    <v-text-field
      v-model="custosIndiretos"
      label="Custos indiretos (%)"
      inputmode="decimal"
      suffix="%"
      hint="Luz, linha, agulha, desgaste da máquina."
      persistent-hint
    />

    <v-text-field
      v-model="margemLucro"
      label="Margem de lucro (%)"
      inputmode="decimal"
      suffix="%"
      hint="Acréscimo sobre o custo, não percentual do preço final."
      persistent-hint
    />

    <CartaoResumo
      rotulo="Custo dos materiais"
      :valor="moeda(resultado?.custoMateriais ?? custoMateriais)"
    />
    <CartaoResumo
      rotulo="Preço sugerido"
      :valor="resultado ? moeda(resultado.precoSugerido) : '—'"
      destaque
    />
    <div v-if="calculando" class="texto-auxiliar">Calculando na API…</div>

    <v-text-field
      v-model="precoAjustado"
      label="Preço ajustado (R$)"
      inputmode="decimal"
      prefix="R$"
      hint="Preencha se quiser arredondar o valor sugerido."
      persistent-hint
    />

    <v-alert
      v-if="!materiais.length"
      type="info"
      variant="tonal"
      rounded="lg"
      density="comfortable"
    >
      Adicione ao menos um material para calcular o preço.
    </v-alert>

    <v-btn
      variant="flat"
      color="primary"
      :loading="aplicando"
      :disabled="!produtoSelecionado || precoFinal === null || calculando"
      @click="aplicarAoProduto"
    >
      Aplicar {{ precoFinal === null ? '' : moeda(precoFinal) }} à peça
    </v-btn>

    <p class="texto-auxiliar">
      O cálculo é feito pela API, com a mesma regra de composição de custos do backend.
    </p>
  </div>
</template>
