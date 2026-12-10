
package br.com.toolschallenge.application.service;

import br.com.toolschallenge.application.port.in.ConsultarTransacaoUseCase;
import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.exception.TransacaoNaoEncontradaException;
import br.com.toolschallenge.domain.model.Transacao;

import java.util.List;

public class ConsultarTransacaoService implements ConsultarTransacaoUseCase {

    private final TransacaoRepositoryPort transacaoRepository;

    public ConsultarTransacaoService(
            TransacaoRepositoryPort transacaoRepository
    ) {
        this.transacaoRepository = transacaoRepository;
    }

    /**
     * Consulta todas as transações cadastradas.
     *
     * @return lista de transações
     */
    @Override
    public List<Transacao> consultarTodas() {
        return transacaoRepository.buscarTodas();
    }

    /**
     * Consulta uma transação pelo identificador.
     *
     * @param id identificador da transação
     * @return transação encontrada
     */
    @Override
    public Transacao consultarPorId(String id) {

        if (id == null || id.isBlank()) {
            throw new TransacaoInvalidaException(
                    "O ID da transação é obrigatório."
            );
        }

        return transacaoRepository.buscarPorId(id)
                .orElseThrow(() -> new TransacaoNaoEncontradaException(
                        "Transação não encontrada: " + id
                ));
    }
}
