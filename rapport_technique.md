# Rapport Technique — EduPlus
**IPD — Institut Polytechnique de Dakar**
**Département Informatique — L3 2025-2026**
**Module : Projet de Développement Web Avancé (PDWA-L3)**

---

## 1. Présentation du projet

EduPlus est une API REST de gestion scolaire développée dans le cadre du Projet de Fin d'Études de Licence 3 Informatique à l'Institut Polytechnique de Dakar. L'objectif est de fournir un backend sécurisé permettant de gérer les étudiants, enseignants, cours et inscriptions avec un contrôle d'accès strict selon les rôles.

---

## 2. Architecture du projet

### 2.1 Architecture en couches
Le projet suit une architecture en couches classique :

- **Controller** → Reçoit les requêtes HTTP et retourne les réponses
- **Service** → Contient la logique métier
- **Repository** → Accède à la base de données via JPA
- **Entity** → Représente les tables de la base de données

### 2.2 Structure des packages

- `config` → SecurityConfig, ApplicationConfig, OpenApiConfig
- `controller` → EtudiantController, EnseignantController, CoursController, AuthController
- `dto` → Request et Response (séparation des données internes et externes)
- `entity` → User, Role, Etudiant, Enseignant, Cours, Inscription
- `exception` → GlobalExceptionHandler, exceptions personnalisées
- `repository` → Interfaces Spring Data JPA
- `security` → JwtService, JwtAuthenticationFilter
- `service` → Interfaces et implémentations de la logique métier

### 2.3 Modèle de données

- roles (1) → users (N)
- users (1) → etudiants (1)
- users (1) → enseignants (1)
- enseignants (1) → cours (N)
- etudiants (N) → inscriptions (N) → cours (N)

---

## 3. Choix techniques

### 3.1 Spring Boot 3.5
Nous avons choisi Spring Boot pour sa facilité de configuration et son écosystème riche. La version 3.5 nous permet d'utiliser Jakarta EE 10 et Java 21 avec les dernières fonctionnalités.

### 3.2 JWT (JSON Web Token)
L'authentification stateless par JWT a été choisie car elle est adaptée aux API REST. Le token est signé avec l'algorithme HS384 et expire après 24 heures. Chaque requête doit inclure le token dans le header Authorization : Bearer {token}.

### 3.3 Spring Security
Spring Security gère le contrôle d'accès via @PreAuthorize sur chaque endpoint. Trois rôles sont définis : ADMIN, ENSEIGNANT, ETUDIANT. Un filtre JWT personnalisé (JwtAuthenticationFilter) intercepte chaque requête et valide le token.

### 3.4 JPA / Hibernate
Spring Data JPA avec Hibernate simplifie l'accès à la base de données via des interfaces Repository. La pagination est gérée automatiquement via l'objet Pageable.

### 3.5 PostgreSQL
PostgreSQL a été choisi pour sa robustesse et sa compatibilité avec Spring Boot. Le schéma est géré automatiquement via ddl-auto: update.

### 3.6 SpringDoc OpenAPI 3 (Swagger UI)
Swagger UI permet de documenter et tester l'API directement depuis le navigateur. La version 2.7.0 a été choisie pour sa compatibilité avec Spring Boot 3.5.

---

## 4. Fonctionnalités implémentées

### 4.1 Authentification JWT
- Inscription d'un utilisateur avec hachage BCrypt du mot de passe
- Connexion avec génération d'un token JWT signé
- Filtre JWT qui valide le token sur chaque requête protégée
- WHITE_LIST pour les endpoints publics (login, register, swagger)

### 4.2 CRUD complet
- **Etudiant** : GET paginé, GET par id, POST, PUT, DELETE
- **Enseignant** : GET paginé, GET par id, POST, PUT, DELETE
- **Cours** : GET paginé, GET par id, POST, PUT, DELETE
- **Inscription** : POST, GET par étudiant

### 4.3 Upload de fichiers
- Upload photo profil (JPG/PNG, moins de 2Mo) pour étudiant et enseignant
- Upload document PDF pour étudiant
- Validation du type MIME et de la taille
- Stockage local avec nom unique généré par UUID

### 4.4 Gestion des exceptions
GlobalExceptionHandler centralisé avec ProblemDetail :
- 400 Bad Request → erreurs de validation @Valid
- 401 Unauthorized → credentials incorrects
- 403 Forbidden → accès refusé
- 404 Not Found → ressource introuvable
- 409 Conflict → email déjà utilisé
- 413 Payload Too Large → fichier trop volumineux
- 500 Internal Server Error → erreur inattendue

### 4.5 Contrôle d'accès par rôle
- ADMIN → accès complet (CRUD)
- ENSEIGNANT → lecture des étudiants et enseignants
- ETUDIANT → upload de sa propre photo et document

---

## 5. Difficultés rencontrées

### 5.1 Incompatibilité SpringDoc / Spring Boot
La version SpringDoc 2.5.0 était incompatible avec Spring Boot 3.5.0 causant une erreur NoSuchMethodError au démarrage. Après plusieurs tests, la version 2.7.0 s'est avérée compatible.

### 5.2 Configuration Spring Security
La configuration de la WHITE_LIST pour permettre l'accès à Swagger tout en protégeant les autres endpoints a nécessité plusieurs ajustements notamment pour les patterns /v3/api-docs/** et /swagger-ui/**.

### 5.3 GlobalExceptionHandler
Le handler générique Exception.class interceptait les exceptions personnalisées avant leurs handlers spécifiques. La solution a été de créer des exceptions dédiées (EmailAlreadyExistsException) avec leurs propres handlers.

---

## 6. Améliorations possibles

- Déploiement sur un serveur cloud (Railway, Render, AWS)
- Ajout d'un frontend Angular ou React
- Envoi d'emails de confirmation à l'inscription
- Refresh token pour renouveler le JWT sans reconnexion
- Tests unitaires et d'intégration (JUnit, Mockito)
- Dockerisation de l'application

---

## 7. Conclusion

Le projet EduPlus répond à l'ensemble des exigences du cahier des charges. L'API REST est sécurisée, documentée et testée. Les fonctionnalités principales (authentification JWT, CRUD paginé, upload de fichiers, gestion des exceptions) sont toutes implémentées et fonctionnelles. Ce projet nous a permis de maîtriser les concepts avancés du développement web backend avec Spring Boot.

---

## 8. Auteurs
- **El hadj Abdoulaye Ba** — L3 Génie Logiciel, IPD Dakar 2025-2026

---

*Institut Polytechnique de Dakar — Département Informatique*
*Année académique 2025-2026*