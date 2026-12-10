package br.com.toolschallenge.application.port.in;

import br.com.toolschallenge.domain.model.Transacao;

public interface RealizarPagamentoUseCase {

    Transacao realizar(Transacao transacao);

}
