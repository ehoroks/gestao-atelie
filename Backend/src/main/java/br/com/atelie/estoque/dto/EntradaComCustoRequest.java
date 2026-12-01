package br.com.atelie.estoque.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Custo opcional; apenas materiais podem receber custo unitario. */
public record EntradaComCustoRequest(
        @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal quantidade,
        @Size(max = 500) String motivo,
        @DecimalMin("0.00") @Digits(integer = 10, fraction = 4) BigDecimal custoUnitario
) { }
