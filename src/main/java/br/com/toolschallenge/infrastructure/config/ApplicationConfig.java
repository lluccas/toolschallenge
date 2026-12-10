package br.com.toolschallenge.infrastructure.config;

import br.com.toolschallenge.application.port.out.PaymentGatewayPort;
import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.application.service.ConsultarTransacaoService;
import br.com.toolschallenge.application.service.EstornarPagamentoService;
import br.com.toolschallenge.application.service.RealizarPagamentoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public RealizarPagamentoService realizarPagamentoService(
            TransacaoRepositoryPort repository,
            PaymentGatewayPort paymentGateway) {

        return new RealizarPagamentoService(repository, paymentGateway);
    }

    @Bean
    public ConsultarTransacaoService consultarTransacaoService(
            TransacaoRepositoryPort repository) {

        return new ConsultarTransacaoService(repository);
    }

    @Bean
    public EstornarPagamentoService estornarPagamentoService(
            TransacaoRepositoryPort repository) {

        return new EstornarPagamentoService(repository);
    }
}
