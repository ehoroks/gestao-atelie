package br.com.atelie.catalogo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/** RF29: composicao informada pela proprietaria para calcular o preco da peca. */
public record PrecoSugeridoRequest(
        @NotEmpty List<@Valid Material> materiais,
        @NotNull @DecimalMin("0") @Digits(integer = 5, fraction = 2) BigDecimal custosIndiretos,
        @NotNull @DecimalMin("0") @Digits(integer = 5, fraction = 2) BigDecimal margemLucro,
        @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal precoAjustado
) {
    public record Material(
            @NotNull Long insumoId,
            @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal quantidade
    ) { }
}
