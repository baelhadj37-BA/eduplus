package com.eduplus.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre JWT exécuté une seule fois par requête.
 * Vérifie la présence et la validité du token JWT dans le header Authorization.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Service de gestion des tokens JWT
    private final JwtService jwtService;

    // Service de chargement des utilisateurs
    private final UserDetailsService userDetailsService;

    /**
     * Exempte du filtre JWT tout ce qui n'est pas un endpoint API protégé.
     * - /api/v1/auth/** → public (register, login)
     * - Tout ce qui ne commence pas par /api/ → public (swagger, api-docs, webjars...)
     * - /api/** (sauf auth) → protégé, nécessite un token JWT
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Bypass si ce n'est pas un endpoint /api/ OU si c'est /api/v1/auth
        return !path.startsWith("/api/") || path.startsWith("/api/v1/auth");
    }

    /**
     * Logique principale du filtre JWT.
     * 1. Vérifie la présence du header Authorization avec un token Bearer
     * 2. Extrait et valide le token JWT
     * 3. Authentifie l'utilisateur dans le contexte de sécurité Spring
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Récupération du header Authorization
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // Si pas de token Bearer → on laisse passer sans authentifier
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extraction du token (suppression du préfixe "Bearer ")
        jwt = authHeader.substring(7);

        // Extraction de l'email depuis le token JWT
        userEmail = jwtService.extractUsername(jwt);

        // Si email valide et pas encore authentifié dans le contexte
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Chargement de l'utilisateur depuis la base de données
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // Validation du token JWT
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Création du token d'authentification Spring Security
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                // Ajout des détails de la requête HTTP
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Enregistrement de l'authentification dans le contexte de sécurité
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Passage au filtre suivant dans la chaîne
        filterChain.doFilter(request, response);
    }
}