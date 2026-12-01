package br.com.atelie.venda.dto;

import br.com.atelie.venda.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

public record VendaCompletaRequest(
        @Positive Long clienteId,
        @NotEmpty List<@Valid Item> itens,
        @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal desconto,
        @NotNull FormaPagamento formaPagamento
) {
    public record Item(
            @NotNull @Positive Long produtoId,
            @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal quantidade
    ) { }
}
