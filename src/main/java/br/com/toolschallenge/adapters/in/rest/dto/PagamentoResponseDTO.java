
package br.com.toolschallenge.adapters.in.rest.dto;

public record PagamentoResponseDTO(
        TransacaoResponseDTO transacao
) {

    public record TransacaoResponseDTO(
            String cartao,
            String id,
            DescricaoDTO descricao,
            FormaPagamentoDTO formaPagamento
    ) {
    }

    public record DescricaoDTO(
            String valor,
            String dataHora,
            String estabelecimento,
            String nsu,
            String codigoAutorizacao,
            String status
    ) {
    }

    public record FormaPagamentoDTO(
            String tipo,
            String parcelas
    ) {
    }
}
