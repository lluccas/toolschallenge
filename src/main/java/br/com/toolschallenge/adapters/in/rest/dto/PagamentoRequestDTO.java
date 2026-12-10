
package br.com.toolschallenge.adapters.in.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PagamentoRequestDTO(

        @NotBlank(message = "O cartão é obrigatório.")
        @Pattern(
                regexp = "^\\*{4} \\*{4} \\*{4} \\d{4}$",
                message = "O cartão deve estar mascarado no formato **** **** **** 1234."
        )
        String cartao,

        @NotBlank(message = "O ID da transação é obrigatório.")
        @Size(max = 100, message = "O ID deve ter no máximo 100 caracteres.")
        String id,

        @NotNull(message = "O valor é obrigatório.")
        @DecimalMin(
                value = "0.01",
                message = "O valor deve ser maior que zero."
        )
        BigDecimal valor,

        @NotBlank(message = "O estabelecimento é obrigatório.")
        @Size(max = 150, message = "O estabelecimento deve ter no máximo 150 caracteres.")
        String estabelecimento,

        @NotBlank(message = "O tipo de pagamento é obrigatório.")
        @Size(max = 50, message = "O tipo de pagamento deve ter no máximo 50 caracteres.")
        String tipo,

        @NotNull(message = "A quantidade de parcelas é obrigatória.")
        @Positive(message = "A quantidade de parcelas deve ser positiva.")
        Integer parcelas

) {
}
