
package br.com.toolschallenge.adapters.in.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PagamentoRequestDTO(

        @NotNull(message = "A transação é obrigatória.")
        @Valid
        TransacaoRequestDTO transacao

) {

        public record TransacaoRequestDTO(

                @NotBlank(message = "O cartão é obrigatório.")
                @Pattern(
                        regexp = "^\\d{4}\\*{8}\\d{4}$",
                        message = "O cartão deve estar mascarado no formato 4444********1234."
                )
                String cartao,

                @NotBlank(message = "O ID da transação é obrigatório.")
                @Size(max = 100, message = "O ID deve ter no máximo 100 caracteres.")
                String id,

                @NotNull(message = "A descrição é obrigatória.")
                @Valid
                DescricaoRequestDTO descricao,

                @NotNull(message = "A forma de pagamento é obrigatória.")
                @Valid
                FormaPagamentoRequestDTO formaPagamento

        ) {
        }

        public record DescricaoRequestDTO(

                @NotBlank(message = "O valor é obrigatório.")
                @DecimalMin(
                        value = "0.00",
                        inclusive = false,
                        message = "O valor deve ser maior que zero."
                )
                String valor,

                @NotBlank(message = "A data e hora são obrigatórias.")
                String dataHora,

                @NotBlank(message = "O estabelecimento é obrigatório.")
                @Size(max = 150, message = "O estabelecimento deve ter no máximo 150 caracteres.")
                String estabelecimento

        ) {
        }

        public record FormaPagamentoRequestDTO(

                @NotBlank(message = "O tipo de pagamento é obrigatório.")
                String tipo,

                @NotBlank(message = "A quantidade de parcelas é obrigatória.")
                @Pattern(
                        regexp = "^[1-9]\\d*$",
                        message = "A quantidade de parcelas deve ser maior que zero."
                )
                String parcelas

        ) {
        }
}
