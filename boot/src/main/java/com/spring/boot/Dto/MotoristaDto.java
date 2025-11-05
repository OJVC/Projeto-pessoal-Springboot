package com.spring.boot.Dto;

import com.spring.boot.Entities.Motorista;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO para exibir dados do motorista (sem a senha)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MotoristaDto {

    private Long id;
    private String nome;
    private String email;

    // Método helper para converter a Entidade em DTO
    public static MotoristaDto fromEntity(Motorista motorista) {
        return new MotoristaDto(
                motorista.getId(),
                motorista.getNome(),
                motorista.getEmail()
        );
    }
}