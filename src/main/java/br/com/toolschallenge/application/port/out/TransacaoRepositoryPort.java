package br.com.toolschallenge.application.port.out;

import br.com.toolschallenge.domain.model.Transacao;
import java.util.List;
import java.util.Optional;

public interface TransacaoRepositoryPort {

    Transacao salvar(Transacao transacao);

    Optional<Transacao> buscarPorId(String id);

    List<Transacao> buscarTodas();

}
