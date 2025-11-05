package com.spring.boot.Repositories;

import com.spring.boot.Entities.Viagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ViagemRepository extends JpaRepository<Viagem, Long> {

    // Método customizado para buscar todas as viagens de um motorista específico
    List<Viagem> findByMotoristaId(Long motoristaId);
}