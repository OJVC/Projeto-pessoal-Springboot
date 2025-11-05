package com.spring.boot.Services;

import com.spring.boot.Repositories.MotoristaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Este serviço é usado pelo Spring Security para carregar o usuário
// (no nosso caso, Motorista) pelo username (no nosso caso, email)
@Service
public class AuthorizationService implements UserDetailsService {

    @Autowired
    private MotoristaRepository motoristaRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Busca o motorista no banco pelo email
        return motoristaRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Motorista não encontrado com o email: " + username));
    }
}