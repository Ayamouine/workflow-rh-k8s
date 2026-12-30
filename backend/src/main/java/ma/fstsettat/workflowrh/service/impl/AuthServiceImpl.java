package ma.fstsettat.workflowrh.service.impl;

import ma.fstsettat.workflowrh.dto.auth.LoginRequestDTO;
import ma.fstsettat.workflowrh.dto.auth.LoginResponseDTO;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.security.JwtService;
import ma.fstsettat.workflowrh.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, UserRepository userRepository, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().trim(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable après authentification"));

        String token = jwtService.generateToken(userDetails);

        return new LoginResponseDTO(
                token,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole() != null ? user.getRole().getName().name() : null,
                user.isActive()
        );
    }
}
