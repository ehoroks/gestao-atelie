package br.com.atelie.encomenda;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EncomendaEdicaoRequest(
        @NotNull @Positive Long clienteId,
        @NotBlank @Size(max = 500) String descricao,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal valor,
        @NotNull LocalDate dataPrevistaEntrega,
        @Size(max = 1000) String observacoes
) { }
