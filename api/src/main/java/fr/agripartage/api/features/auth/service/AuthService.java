package fr.agripartage.api.features.auth.service;

import fr.agripartage.api.features.auth.dto.AuthResponse;
import fr.agripartage.api.features.auth.dto.LoginRequest;
import fr.agripartage.api.features.auth.dto.RegisterRequest;
import fr.agripartage.api.features.auth.model.Utilisateur;
import fr.agripartage.api.features.auth.repository.UtilisateurRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Logique métier d'inscription et de connexion.
 */
@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse inscrire(RegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Un compte existe déjà avec cet email.");
        }

        Utilisateur utilisateur = new Utilisateur(
                request.email(),
                passwordEncoder.encode(request.motDePasse()),
                request.role()
        );
        utilisateurRepository.save(utilisateur);

        String token = jwtService.genererToken(utilisateur, utilisateur.getRole().name());
        return new AuthResponse(token, utilisateur.getEmail(), utilisateur.getRole().name());
    }

    public AuthResponse connecter(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.motDePasse())
        );

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Identifiants invalides."));

        String token = jwtService.genererToken(utilisateur, utilisateur.getRole().name());
        return new AuthResponse(token, utilisateur.getEmail(), utilisateur.getRole().name());
    }
}
