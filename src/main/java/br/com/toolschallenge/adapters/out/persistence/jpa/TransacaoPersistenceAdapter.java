
package br.com.toolschallenge.adapters.out.persistence.jpa;

import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.model.Transacao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TransacaoPersistenceAdapter implements TransacaoRepositoryPort {

    private final TransacaoJpaRepository repository;

    public TransacaoPersistenceAdapter(TransacaoJpaRepository repository) {
        this.repository = repository;
    }

    /**
     * Persiste uma transação no banco de dados.
     *
     * @param transacao transação que será persistida
     * @return transação salva
     */
    @Override
    public Transacao salvar(Transacao transacao) {

        if (transacao == null) {
            throw new TransacaoInvalidaException(
                    "A transação não pode ser nula."
            );
        }

        TransacaoJpaEntity entity = new TransacaoJpaEntity(transacao);

        return repository.save(entity).toDomain();
    }

    /**
     * Busca uma transação pelo identificador.
     *
     * @param id identificador da transação
     * @return transação encontrada ou Optional vazio
     */
    @Override
    public Optional<Transacao> buscarPorId(String id) {
        return repository.findById(id)
                .map(TransacaoJpaEntity::toDomain);
    }

    /**
     * Recupera todas as transações persistidas.
     *
     * @return lista de transações
     */
    @Override
    public List<Transacao> buscarTodas() {
        return repository.findAll()
                .stream()
                .map(TransacaoJpaEntity::toDomain)
                .toList();
    }
}
