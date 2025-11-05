package com.spring.boot.Controller;

import com.spring.boot.Dto.MotoristaCreateDto;
import com.spring.boot.Dto.MotoristaDto;
import com.spring.boot.Entities.Motorista;
import com.spring.boot.Repositories.MotoristaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/motoristas")
@Tag(name = "Motoristas", description = "Endpoints para registro e visualização de motoristas")
public class MotoristaController {

    @Autowired
    private MotoristaRepository motoristaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Operation(summary = "Registra um novo motorista", description = "Endpoint público para criar um novo motorista.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Motorista registrado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Email já cadastrado ou dados inválidos")
    })
    @PostMapping("/registrar")
    public ResponseEntity<MotoristaDto> registrar(@RequestBody @Valid MotoristaCreateDto dto) {
        // Verifica se o email já existe
        if (motoristaRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este email já está em uso.");
        }

        // Criptografa a senha antes de salvar
        String senhaCriptografada = passwordEncoder.encode(dto.getSenha());

        Motorista novoMotorista = new Motorista();
        novoMotorista.setNome(dto.getNome());
        novoMotorista.setEmail(dto.getEmail());
        novoMotorista.setSenha(senhaCriptografada);

        Motorista motoristaSalvo = motoristaRepository.save(novoMotorista);

        return ResponseEntity.status(HttpStatus.CREATED).body(MotoristaDto.fromEntity(motoristaSalvo));
    }

    @Operation(summary = "Busca o motorista logado", description = "Retorna os dados do motorista atualmente autenticado.")
    @GetMapping("/me")
    public ResponseEntity<MotoristaDto> getUsuarioLogado(
            // O Spring injeta o motorista que foi autenticado (via HttpBasic)
            @AuthenticationPrincipal Motorista motoristaLogado
    ) {
        if (motoristaLogado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(MotoristaDto.fromEntity(motoristaLogado));
    }
}