
package br.com.toolschallenge.adapters.out.legacy;

import br.com.toolschallenge.application.port.out.PaymentGatewayPort;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.model.Transacao;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.UUID;

@Component
public class LegacyPaymentAdapter implements PaymentGatewayPort {

    /**
     * Simula a comunicação com um sistema legado de pagamentos.
     *
     * Gera identificadores fictícios de autorização e registra
     * a aprovação na transação.
     *
     * Esta implementação não realiza comunicação bancária real.
     */
    @Override
    public Transacao autorizar(Transacao transacao) {

        if (transacao == null) {
            throw new TransacaoInvalidaException(
                    "A transação não pode ser nula."
            );
        }

        String nsu = UUID.randomUUID()
                .toString()
                .substring(0, 12)
                .toUpperCase(Locale.ROOT);

        String codigoAutorizacao = UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase(Locale.ROOT);

        transacao.getDescricao().registrarAutorizacao(
                nsu,
                codigoAutorizacao
        );

        return transacao;
    }
}
