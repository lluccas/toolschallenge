
package br.com.toolschallenge.application.service;

import br.com.toolschallenge.application.port.in.EstornarPagamentoUseCase;
import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.exception.TransacaoNaoEncontradaException;
import br.com.toolschallenge.domain.model.Transacao;

public class EstornarPagamentoService implements EstornarPagamentoUseCase {

    private final TransacaoRepositoryPort transacaoRepository;

    public EstornarPagamentoService(
            TransacaoRepositoryPort transacaoRepository
    ) {
        this.transacaoRepository = transacaoRepository;
    }

    /**
     * Realiza o estorno de uma transação autorizada.
     *
     * @param id identificador da transação
     * @return transação com status CANCELADO
     */
    @Override
    public Transacao estornar(String id) {

        if (id == null || id.isBlank()) {
            throw new TransacaoInvalidaException(
                    "O ID da transação é obrigatório."
            );
        }

        Transacao transacao = transacaoRepository.buscarPorId(id)
                .orElseThrow(() -> new TransacaoNaoEncontradaException(
                        "Transação não encontrada: " + id
                ));

        // A regra de negócio de estorno é responsabilidade do domínio.
        transacao.getDescricao().cancelar();

        // Persiste o novo estado da transação.
        return transacaoRepository.salvar(transacao);
    }
}
