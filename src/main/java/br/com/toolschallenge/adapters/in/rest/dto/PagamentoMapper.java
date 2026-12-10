
package br.com.toolschallenge.adapters.in.rest.dto;

import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.model.Descricao;
import br.com.toolschallenge.domain.model.FormaPagamento;
import br.com.toolschallenge.domain.model.Transacao;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;

import java.time.LocalDateTime;
import java.util.Locale;

public class PagamentoMapper {

    private PagamentoMapper() {
        // Evita instanciação da classe utilitária.
    }

    public static Transacao toDomain(PagamentoRequestDTO request) {

        if (request == null) {
            throw new TransacaoInvalidaException(
                    "Os dados do pagamento são obrigatórios."
            );
        }

        String tipoNormalizado = request.tipo()
                .trim()
                .toUpperCase(Locale.ROOT)
                .replace(" ", "_");

        TipoPagamento tipo;

        try {
            tipo = TipoPagamento.valueOf(tipoNormalizado);
        } catch (IllegalArgumentException ex) {
        throw new IllegalArgumentException(
                "Tipo de pagamento inválido: " + request.tipo(),
                ex
        );
    }

        Descricao descricao = new Descricao(
                request.valor(),
                LocalDateTime.now(),
                request.estabelecimento()
        );

        FormaPagamento formaPagamento = new FormaPagamento(
                tipo,
                request.parcelas()
        );

        return new Transacao(
                request.cartao(),
                request.id(),
                descricao,
                formaPagamento
        );
    }

    public static PagamentoResponseDTO toResponse(Transacao transacao) {

        if (transacao == null) {
            throw new IllegalArgumentException(
                    "A transação não pode ser nula."
            );
        }

        var descricao = transacao.getDescricao();
        var formaPagamento = transacao.getFormaPagamento();

        return new PagamentoResponseDTO(
                transacao.getCartao(),
                transacao.getId(),
                new PagamentoResponseDTO.DescricaoDTO(
                        descricao.getValor(),
                        descricao.getDataHora(),
                        descricao.getEstabelecimento(),
                        descricao.getNsu(),
                        descricao.getCodigoAutorizacao(),
                        descricao.getStatus() != null
                                ? descricao.getStatus().name()
                                : null
                ),
                new PagamentoResponseDTO.FormaPagamentoDTO(
                        formaPagamento.getTipo().name().replace("_", " "),
                        formaPagamento.getParcelas()
                )
        );
    }
}
