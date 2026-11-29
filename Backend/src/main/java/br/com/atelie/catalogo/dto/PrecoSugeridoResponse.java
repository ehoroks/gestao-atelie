package br.com.atelie.catalogo.dto;

import br.com.atelie.estoque.UnidadeMedida;

import java.math.BigDecimal;
import java.util.List;

/** Resultado do calculo RF29, com o detalhamento dos materiais. */
public record PrecoSugeridoResponse(
        Long produtoId,
        String produtoNome,
        List<Material> materiais,
        BigDecimal custoMateriais,
        BigDecimal percentualCustosIndiretos,
        BigDecimal margemLucro,
        BigDecimal precoSugerido,
        BigDecimal precoAjustado,
        BigDecimal precoFinal
) {
    public record Material(
            Long insumoId,
            String nome,
            UnidadeMedida unidadeMedida,
            BigDecimal quantidade,
            BigDecimal custoUnitario,
            BigDecimal custo
    ) { }
}
