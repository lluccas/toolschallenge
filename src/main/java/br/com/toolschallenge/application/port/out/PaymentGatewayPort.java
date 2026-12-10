package br.com.toolschallenge.application.port.out;

import br.com.toolschallenge.domain.model.Transacao;

public interface PaymentGatewayPort {

    Transacao autorizar(Transacao transacao);

}
