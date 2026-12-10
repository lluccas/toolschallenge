
package br.com.toolschallenge.adapters.in.rest.dto;

import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.model.Descricao;
import br.com.toolschallenge.domain.model.FormaPagamento;
import br.com.toolschallenge.domain.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class PagamentoMapper {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private PagamentoMapper() {
        // Evita instanciação da classe utilitária.
    }

    public static Transacao toDomain(PagamentoRequestDTO request) {

        if (request == null || request.transacao() == null) {
            throw new IllegalArgumentException("A transação é obrigatória.");
        }

        var transacao = request.transacao();
        var descricaoRequest = transacao.descricao();
        var formaPagamentoRequest = transacao.formaPagamento();

        if (descricaoRequest == null || formaPagamentoRequest == null) {
            throw new IllegalArgumentException(
                    "A descrição e a forma de pagamento são obrigatórias."
            );
        }

        try {
            BigDecimal valor = new BigDecimal(descricaoRequest.valor());

            LocalDateTime dataHora = LocalDateTime.parse(
                    descricaoRequest.dataHora(),
                    FORMATTER
            );

            Integer parcelas = Integer.valueOf(formaPagamentoRequest.parcelas());

            TipoPagamento tipo = TipoPagamento.valueOf(
                    formaPagamentoRequest.tipo()
                            .trim()
                            .toUpperCase(Locale.ROOT)
                            .replace(" ", "_")
            );

            Descricao descricao = new Descricao(
                    valor,
                    dataHora,
                    descricaoRequest.estabelecimento()
            );

            FormaPagamento formaPagamento = new FormaPagamento(tipo, parcelas);

            return new Transacao(
                    transacao.cartao(),
                    transacao.id(),
                    descricao,
                    formaPagamento
            );

        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Dados inválidos na transação: " + e.getMessage()
            );
        }
    }

    public static PagamentoResponseDTO toResponse(Transacao transacao) {

        if (transacao == null) {
            throw new IllegalArgumentException("A transação não pode ser nula.");
        }

        var descricao = transacao.getDescricao();
        var formaPagamento = transacao.getFormaPagamento();

        var descricaoDTO = new PagamentoResponseDTO.DescricaoDTO(
                descricao.getValor().toPlainString(),
                descricao.getDataHora().format(FORMATTER),
                descricao.getEstabelecimento(),
                descricao.getNsu(),
                descricao.getCodigoAutorizacao(),
                descricao.getStatus().name()
        );

        var formaPagamentoDTO = new PagamentoResponseDTO.FormaPagamentoDTO(
                formaPagamento.getTipo().name().replace("_", " "),
                formaPagamento.getParcelas().toString()
        );

        var transacaoDTO = new PagamentoResponseDTO.TransacaoResponseDTO(
                transacao.getCartao(),
                transacao.getId(),
                descricaoDTO,
                formaPagamentoDTO
        );

        return new PagamentoResponseDTO(transacaoDTO);
    }
}
