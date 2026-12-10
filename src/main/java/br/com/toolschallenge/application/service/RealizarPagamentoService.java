
package br.com.toolschallenge.application.service;

import br.com.toolschallenge.application.port.in.RealizarPagamentoUseCase;
import br.com.toolschallenge.application.port.out.PaymentGatewayPort;
import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.model.Transacao;

public class RealizarPagamentoService implements RealizarPagamentoUseCase {

    private final TransacaoRepositoryPort transacaoRepository;
    private final PaymentGatewayPort paymentGateway;

    public RealizarPagamentoService(
            TransacaoRepositoryPort transacaoRepository,
            PaymentGatewayPort paymentGateway
    ) {
        this.transacaoRepository = transacaoRepository;
        this.paymentGateway = paymentGateway;
    }

    /**
     * Executa o fluxo de realização de pagamento.
     *
     * @param transacao transação recebida para processamento
     * @return transação autorizada e persistida
     */
    @Override
    public Transacao realizar(Transacao transacao) {

        if (transacao == null) {
            throw new TransacaoInvalidaException(
                    "A transação não pode ser nula."
            );
        }

        boolean transacaoExiste = transacaoRepository
                .buscarPorId(transacao.getId())
                .isPresent();

        if (transacaoExiste) {
            throw new TransacaoInvalidaException(
                    "Já existe uma transação com este ID: "
                            + transacao.getId()
            );
        }

        Transacao transacaoAutorizada = paymentGateway.autorizar(transacao);

        return transacaoRepository.salvar(transacaoAutorizada);
    }
}
