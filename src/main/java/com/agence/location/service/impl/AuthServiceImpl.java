package com.agence.location.service.impl;

import com.agence.location.dao.ClientRepository;
import com.agence.location.dao.RoleRepository;
import com.agence.location.dao.UtilisateurRepository;
import com.agence.location.dto.request.LoginRequest;
import com.agence.location.dto.request.RefreshTokenRequest;
import com.agence.location.dto.request.RegisterRequest;
import com.agence.location.dto.response.AuthResponse;
import com.agence.location.entities.Client;
import com.agence.location.entities.Role;
import com.agence.location.entities.Utilisateur;
import com.agence.location.entities.enums.RoleNom;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ConflictException;
import com.agence.location.security.CustomUserDetailsService;
import com.agence.location.security.JwtService;
import com.agence.location.security.UserPrincipal;
import com.agence.location.service.interfaces.AuthService;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (utilisateurRepository.existsByUsername(r.username())) {
            throw new ConflictException("Ce nom d'utilisateur est déjà utilisé.");
        }
        if (utilisateurRepository.existsByEmail(r.email()) || clientRepository.existsByEmail(r.email())) {
            throw new ConflictException("Cette adresse e-mail est déjà utilisée.");
        }
        if (clientRepository.existsByNumeroPermis(r.numeroPermis())) {
            throw new ConflictException("Ce numéro de permis est déjà enregistré.");
        }
        Role roleClient = roleRepository.findByNom(RoleNom.CLIENT)
                .orElseThrow(() -> new BusinessException("ROLE_ABSENT", "Le rôle CLIENT n'est pas initialisé."));

        Set<Role> roles = new HashSet<>();
        roles.add(roleClient);
        Utilisateur utilisateur = utilisateurRepository.save(Utilisateur.builder()
                .username(r.username())
                .password(passwordEncoder.encode(r.password()))
                .email(r.email())
                .actif(true)
                .roles(roles)
                .build());

        clientRepository.save(Client.builder()
                .nom(r.nom())
                .prenom(r.prenom())
                .email(r.email())
                .telephone(r.telephone())
                .dateNaissance(r.dateNaissance())
                .numeroPermis(r.numeroPermis())
                .datePermis(r.datePermis())
                .utilisateur(utilisateur)
                .build());

        return tokens(new UserPrincipal(utilisateur));
    }

    @Override
    public AuthResponse login(LoginRequest r) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(r.username(), r.password()));
        return tokens((UserPrincipal) auth.getPrincipal());
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest r) {
        try {
            if (!jwtService.isRefreshToken(r.refreshToken())) {
                throw new BadCredentialsException("Ce jeton n'est pas un jeton de rafraîchissement.");
            }
            String username = jwtService.extractUsername(r.refreshToken());
            UserPrincipal principal = (UserPrincipal) userDetailsService.loadUserByUsername(username);
            if (!principal.isEnabled()) {
                throw new DisabledException("Compte désactivé.");
            }
            return tokens(principal);
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            throw new BadCredentialsException("Jeton de rafraîchissement invalide ou expiré.");
        }
    }

    private AuthResponse tokens(UserPrincipal principal) {
        Set<String> roles = principal.getAuthorities().stream()
                .map(a -> a.getAuthority()).collect(Collectors.toSet());
        return new AuthResponse(
                jwtService.generateAccessToken(principal),
                jwtService.generateRefreshToken(principal),
                TOKEN_TYPE,
                jwtService.getAccessExpirationMs(),
                principal.getUsername(),
                roles);
    }
}
