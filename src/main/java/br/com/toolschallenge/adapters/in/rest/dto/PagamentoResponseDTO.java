
package br.com.toolschallenge.adapters.in.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponseDTO(

        // Cartão sempre apresentado de forma mascarada.
        String cartao,

        // Identificador único da transação.
        String id,

        // Informações da transação e retorno da autorização.
        DescricaoDTO descricao,

        // Modalidade e quantidade de parcelas.
        FormaPagamentoDTO formaPagamento

) {

    public record DescricaoDTO(
            BigDecimal valor,
            LocalDateTime dataHora,
            String estabelecimento,
            String nsu,
            String codigoAutorizacao,
            String status
    ) {
    }

    public record FormaPagamentoDTO(
            String tipo,
            Integer parcelas
    ) {
    }
}
