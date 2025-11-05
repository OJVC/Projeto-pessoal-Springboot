package com.spring.boot.Repositories;

import com.spring.boot.Entities.Motorista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MotoristaRepository extends JpaRepository<Motorista, Long> {

    // Método necessário para o Spring Security (AuthorizationService)
    // encontrar o usuário pelo email (que estamos usando como username)
    Optional<Motorista> findByEmail(String email);
}