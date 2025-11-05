package com.spring.boot.Controller;

import com.spring.boot.Dto.ViagemDto;
import com.spring.boot.Entities.Motorista;
import com.spring.boot.Entities.Viagem;
import com.spring.boot.Repositories.ViagemRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/viagens")
@Tag(name = "Viagens", description = "Endpoints para gerenciamento de viagens (requer autenticação)")
@SecurityRequirement(name = "basicAuth") // Informa ao Swagger que precisa de auth
public class ViagemController {

    @Autowired
    private ViagemRepository viagemRepository;

    @Operation(summary = "Cria uma nova viagem", description = "Cria uma nova viagem associada ao motorista logado.")
    @PostMapping
    public ResponseEntity<ViagemDto> criarViagem(
            @RequestBody @Valid ViagemDto dto,
            @AuthenticationPrincipal Motorista motoristaLogado
    ) {
        // Converte DTO para Entidade
        Viagem novaViagem = dto.toEntity();
        
        // Associa a viagem ao motorista que está logado
        // Isso garante que "o motorista que cadastra a viagem"
        novaViagem.setMotorista(motoristaLogado); 

        Viagem viagemSalva = viagemRepository.save(novaViagem);
        return ResponseEntity.status(HttpStatus.CREATED).body(ViagemDto.fromEntity(viagemSalva));
    }

    @Operation(summary = "Lista todas as viagens do motorista logado")
    @GetMapping
    public ResponseEntity<List<ViagemDto>> listarMinhasViagens(
            @AuthenticationPrincipal Motorista motoristaLogado
    ) {
        List<Viagem> viagens = viagemRepository.findByMotoristaId(motoristaLogado.getId());
        
        List<ViagemDto> dtos = viagens.stream()
                .map(ViagemDto::fromEntity) // Converte cada Viagem para ViagemDto
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Busca uma viagem específica por ID")
    @GetMapping("/{id}")
    public ResponseEntity<ViagemDto> buscarViagemPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Motorista motoristaLogado
    ) {
        Viagem viagem = buscarEVerificarPermissao(id, motoristaLogado);
        return ResponseEntity.ok(ViagemDto.fromEntity(viagem));
    }

    @Operation(summary = "Atualiza uma viagem")
    @PutMapping("/{id}")
    public ResponseEntity<ViagemDto> atualizarViagem(
            @PathVariable Long id,
            @RequestBody @Valid ViagemDto dto,
            @AuthenticationPrincipal Motorista motoristaLogado
    ) {
        // Garante que o motorista logado é o dono da viagem
        Viagem viagemExistente = buscarEVerificarPermissao(id, motoristaLogado);

        // Atualiza os dados
        viagemExistente.setDestino(dto.getDestino());
        viagemExistente.setDataPartida(dto.getDataPartida());
        // O motorista não muda

        Viagem viagemAtualizada = viagemRepository.save(viagemExistente);
        return ResponseEntity.ok(ViagemDto.fromEntity(viagemAtualizada));
    }

    @Operation(summary = "Exclui uma viagem")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarViagem(
            @PathVariable Long id,
            @AuthenticationPrincipal Motorista motoristaLogado
    ) {
        Viagem viagem = buscarEVerificarPermissao(id, motoristaLogado);
        viagemRepository.delete(viagem);
        return ResponseEntity.noContent().build();
    }


    /**
     * Método utilitário privado para buscar uma viagem e verificar se 
     * o motorista logado tem permissão para acessá-la.
     */
    private Viagem buscarEVerificarPermissao(Long idViagem, Motorista motoristaLogado) {
        Viagem viagem = viagemRepository.findById(idViagem)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viagem não encontrada"));

        // Regra de segurança: Verifica se o ID do motorista na viagem é o mesmo
        // do motorista que está logado.
        if (!viagem.getMotorista().getId().equals(motoristaLogado.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para acessar esta viagem.");
        }
        
        return viagem;
    }
}