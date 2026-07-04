# EduPlus — Système de Gestion Scolaire
**IPD — Institut Polytechnique de Dakar | L3 Informatique 2025-2026**

## 📋 Description
EduPlus est une API REST sécurisée de gestion scolaire développée avec Spring Boot 3.
Elle permet de gérer les étudiants, enseignants, cours et inscriptions avec un contrôle
d'accès basé sur les rôles (ADMIN, ENSEIGNANT, ETUDIANT).

---

## 🛠️ Technologies utilisées
- **Java 21**
- **Spring Boot 3.5**
- **Spring Security + JWT**
- **JPA / Hibernate**
- **PostgreSQL 18**
- **SpringDoc OpenAPI 3 (Swagger UI)**
- **Lombok**

---

## ⚙️ Prérequis
- Java 21+
- PostgreSQL 18
- Maven (inclus via mvnw)

---

## 🚀 Instructions de démarrage

### 1. Cloner le projet
```bash
git clone https://github.com/votre-username/eduplus.git
cd eduplus
```

### 2. Configurer la base de données
Créer une base de données PostgreSQL :
```sql
CREATE DATABASE eduplus_db;
```

### 3. Variables d'environnement
Modifier `src/main/resources/application.yml` :
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/eduplus_db
    username: postgres
    password: votre_mot_de_passe
```

### 4. Initialiser les données de test
Exécuter le script SQL dans pgAdmin :