package com.spring.boot.Dto;

import com.spring.boot.Entities.Viagem;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// DTO para criar, atualizar e exibir viagens
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViagemDto {

    private Long id;

    @NotBlank(message = "Destino é obrigatório")
    private String destino;

    @NotNull(message = "Data de partida é obrigatória")
    @FutureOrPresent(message = "Data de partida não pode ser no passado")
    private LocalDate dataPartida;

    // Usado apenas na resposta, para sabermos quem é o motorista
    private Long motoristaId;
    private String motoristaNome;


    // Método helper para converter Entidade em DTO
    public static ViagemDto fromEntity(Viagem viagem) {
        return new ViagemDto(
                viagem.getId(),
                viagem.getDestino(),
                viagem.getDataPartida(),
                viagem.getMotorista().getId(),
                viagem.getMotorista().getNome()
        );
    }

    // Método helper para converter DTO em Entidade (sem o motorista,
    // que será pego do contexto de segurança)
    public Viagem toEntity() {
        Viagem viagem = new Viagem();
        viagem.setId(this.id);
        viagem.setDestino(this.destino);
        viagem.setDataPartida(this.dataPartida);
        // O motorista será setado no Controller
        return viagem;
    }
}