package br.com.toolschallenge.adapters.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransacaoJpaRepository
        extends JpaRepository<TransacaoJpaEntity, String> {

}
