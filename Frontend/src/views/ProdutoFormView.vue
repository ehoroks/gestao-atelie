<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { categorias as apiCategorias, fotos, produtos, UNIDADES } from '../services/atelie'
import { avisarErro, executar } from '../composables/aviso'
import { paraNumero } from '../utils/formato'

/**
 * Telas "Nova peça" e "Editar peça" do protótipo, no mesmo componente.
 *
 * RF02: o cadastro envia quantidadeInicial (o backend registra como entrada no
 * estoque) e a foto é um arquivo real: POST /api/fotos devolve a URL que vai
 * para Produto.foto. A edição mostra a foto atual e permite trocá-la.
 */
const route = useRoute()
const router = useRouter()

const id = computed(() => route.params.id)
const editando = computed(() => Boolean(id.value))

const carregando = ref(false)
const salvando = ref(false)
const enviandoFoto = ref(false)
const listaCategorias = ref([])
const arquivoFoto = ref(null)

const form = ref({
  nome: '',
  categoriaId: null,
  preco: '',
  tamanho: '',
  cor: '',
  descricao: '',
  foto: '',
  unidadeMedida: 'UN',
  estoqueMinimo: '1',
  quantidadeInicial: '1',
})

async function carregar() {
  carregando.value = true
  try {
    listaCategorias.value = await apiCategorias.listar()
    if (editando.value) {
      const p = await produtos.buscar(id.value)
      form.value = {
        nome: p.nome ?? '',
        categoriaId: p.categoriaId ?? null,
        preco: p.preco ?? '',
        tamanho: p.tamanho ?? '',
        cor: p.cor ?? '',
        descricao: p.descricao ?? '',
        foto: p.foto ?? '',
        unidadeMedida: p.unidadeMedida ?? 'UN',
        estoqueMinimo: p.estoqueMinimo ?? '0',
      }
    }
  } catch (erro) {
    avisarErro(erro)
  } finally {
    carregando.value = false
  }
}

function validar() {
  if (!form.value.nome.trim()) return 'Informe o nome da peça.'
  if (paraNumero(form.value.preco) === null) return 'Informe um preço válido.'
  if (!editando.value) {
    if (paraNumero(form.value.estoqueMinimo) === null) return 'Informe o estoque mínimo.'
    const quantidade = paraNumero(form.value.quantidadeInicial)
    if (quantidade === null || quantidade < 0) return 'Informe uma quantidade inicial válida.'
  }
  return null
}

async function salvar() {
  const problema = validar()
  if (problema) {
    avisarErro(problema)
    return
  }

  const base = {
    nome: form.value.nome.trim(),
    categoriaId: form.value.categoriaId || null,
    preco: paraNumero(form.value.preco),
    tamanho: form.value.tamanho.trim() || null,
    cor: form.value.cor.trim() || null,
    descricao: form.value.descricao.trim() || null,
    foto: form.value.foto.trim() || null,
  }

  const corpo = editando.value
    ? base
    : {
        ...base,
        unidadeMedida: form.value.unidadeMedida,
        estoqueMinimo: paraNumero(form.value.estoqueMinimo),
        quantidadeInicial: paraNumero(form.value.quantidadeInicial),
      }

  // Envia o arquivo antes da peça: o campo foto espera a URL devolvida.
  if (arquivoFoto.value) {
    const enviada = await executar(enviandoFoto, () => fotos.enviar(arquivoFoto.value))
    if (!enviada) return
    form.value.foto = enviada.url
    corpo.foto = enviada.url
  }

  const salvo = await executar(
    salvando,
    () => (editando.value ? produtos.editar(id.value, corpo) : produtos.criar(corpo)),
    editando.value ? 'Peça atualizada.' : 'Peça cadastrada.',
  )

  if (!salvo) return
  arquivoFoto.value = null
  router.push({ name: 'estoque' })
}

async function desativar() {
  const ok = await executar(
    salvando,
    () => produtos.desativar(id.value),
    'Peça desativada.',
  )
  if (ok) router.push({ name: 'estoque' })
}

onMounted(carregar)
</script>

<template>
  <v-form v-if="!carregando" class="d-flex flex-column ga-4" @submit.prevent="salvar">
    <h2 class="subtitulo-secao">{{ editando ? form.nome || 'Dados da peça' : 'Dados da peça' }}</h2>

    <v-text-field v-model="form.nome" label="Nome *" maxlength="120" autofocus />

    <v-select
      v-model="form.categoriaId"
      :items="listaCategorias"
      item-title="nome"
      item-value="id"
      label="Categoria"
      clearable
      no-data-text="Nenhuma categoria cadastrada"
    >
      <template #append-item>
        <v-divider class="mb-2" />
        <v-list-item to="/categorias" prepend-icon="mdi-plus" title="Gerenciar categorias" />
      </template>
    </v-select>

    <div class="d-flex ga-4">
      <v-text-field v-model="form.tamanho" label="Tamanho" maxlength="40" placeholder="M" />
      <v-text-field v-model="form.cor" label="Cor" maxlength="60" placeholder="Lilás" />
    </div>

    <v-text-field
      v-model="form.preco"
      label="Preço (R$) *"
      inputmode="decimal"
      prefix="R$"
    />

    <!-- Só no cadastro: a edição não aceita estes dois campos. -->
    <template v-if="!editando">
      <v-select
        v-model="form.unidadeMedida"
        :items="UNIDADES"
        label="Unidade de medida *"
      />
      <v-text-field
        v-model="form.estoqueMinimo"
        label="Estoque mínimo *"
        inputmode="decimal"
        hint="Abaixo dessa quantidade a peça aparece no alerta de estoque baixo."
        persistent-hint
      />
      <v-text-field
        v-model="form.quantidadeInicial"
        label="Quantidade inicial *"
        inputmode="decimal"
        hint="Já entra no estoque e fica registrada nas movimentações."
        persistent-hint
      />
    </template>

    <v-textarea v-model="form.descricao" label="Descrição" maxlength="1000" />

    <v-file-input
      v-model="arquivoFoto"
      label="Foto da peça"
      accept="image/jpeg,image/png,image/webp,image/gif"
      prepend-icon="mdi-camera"
      :loading="enviandoFoto"
      :disabled="salvando"
      hint="JPG, PNG, WEBP ou GIF, até 2 MB."
      persistent-hint
      show-size
      clearable
    />

    <v-img
      v-if="form.foto"
      :src="form.foto"
      height="160"
      cover
      rounded="lg"
      class="bg-surface-container"
    />

    <p v-if="!editando" class="texto-auxiliar">
      A quantidade informada já entra no estoque; não é preciso registrar uma entrada depois.
    </p>

    <div class="d-flex flex-wrap ga-3 mt-2">
      <v-btn
        v-if="editando"
        variant="tonal"
        color="error"
        class="flex-grow-1"
        :loading="salvando"
        @click="desativar"
      >
        Desativar
      </v-btn>
      <v-btn
        type="submit"
        variant="flat"
        color="primary"
        class="flex-grow-1"
        :loading="salvando"
      >
        {{ editando ? 'Salvar alterações' : 'Salvar peça' }}
      </v-btn>
    </div>
  </v-form>

  <v-skeleton-loader v-else type="article, actions" />
</template>
