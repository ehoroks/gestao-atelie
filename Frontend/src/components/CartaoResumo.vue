<script setup>
defineProps({
  rotulo: { type: String, required: true },
  valor: { type: [String, Number], required: true },
  destaque: { type: Boolean, default: false },
  figma: { type: Boolean, default: false },
})
</script>

<template>
  <!-- Cartão de número usado no Início, na Nova venda e no Relatório. -->
  <v-sheet
    :color="figma ? '#EDE3FA' : destaque ? 'primary-container' : 'secondary-container'"
    rounded="lg"
    :class="figma ? 'figma-cartao-indicador' : 'pa-4'"
  >
    <div :class="figma ? 'figma-cartao-rotulo' : 'text-body-2 text-medium-emphasis'">{{ rotulo }}</div>
    <div
      class="text-h6 font-weight-medium mt-1"
      :class="figma ? 'figma-cartao-valor' : destaque ? 'text-on-primary-container' : 'text-on-secondary-container'"
    >
      {{ valor }}
    </div>
  </v-sheet>
</template>
