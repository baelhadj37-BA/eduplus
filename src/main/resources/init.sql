-- =============================================
-- EduPlus — Script d'initialisation
-- IPD L3 2025-2026
-- =============================================

-- Insertion des rôles (si pas déjà fait)
INSERT INTO roles (nom) VALUES ('ADMIN') ON CONFLICT (nom) DO NOTHING;
INSERT INTO roles (nom) VALUES ('ENSEIGNANT') ON CONFLICT (nom) DO NOTHING;
INSERT INTO roles (nom) VALUES ('ETUDIANT') ON CONFLICT (nom) DO NOTHING;

-- Insertion des users (mot de passe = "123456" encodé BCrypt)
INSERT INTO users (nom, prenom, email, mot_de_passe, photo_url, role_id)
VALUES
    ('Ba', 'Abdoulaye', 'admin@eduplus.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 1),
    ('Diop', 'Moussa', 'moussa@eduplus.sn', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 2),
    ('Ndiaye', 'Fatou', 'fatou.ndiaye@eduplus.sn', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 2),
    ('Sall', 'Aminata', 'aminata@eduplus.sn', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 3),
    ('Fall', 'Ibrahima', 'ibrahima@eduplus.sn', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 3),
    ('Diallo', 'Mariama', 'mariama@eduplus.sn', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 3),
    ('Gueye', 'Ousmane', 'ousmane@eduplus.sn', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 3),
    ('Mbaye', 'Aissatou', 'aissatou@eduplus.sn', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lheO', null, 3)
    ON CONFLICT (email) DO NOTHING;

-- Insertion des enseignants
INSERT INTO enseignants (specialite, user_id)
VALUES
    ('Informatique', (SELECT id FROM users WHERE email = 'moussa@eduplus.sn')),
    ('Mathématiques', (SELECT id FROM users WHERE email = 'fatou.ndiaye@eduplus.sn'))
    ON CONFLICT DO NOTHING;

-- Insertion des étudiants
INSERT INTO etudiants (matricule, filiere, user_id)
VALUES
    ('IPD2024001', 'Génie Logiciel', (SELECT id FROM users WHERE email = 'aminata@eduplus.sn')),
    ('IPD2024002', 'Réseaux & Télécoms', (SELECT id FROM users WHERE email = 'ibrahima@eduplus.sn')),
    ('IPD2024003', 'Génie Logiciel', (SELECT id FROM users WHERE email = 'mariama@eduplus.sn')),
    ('IPD2024004', 'Intelligence Artificielle', (SELECT id FROM users WHERE email = 'ousmane@eduplus.sn')),
    ('IPD2024005', 'Génie Logiciel', (SELECT id FROM users WHERE email = 'aissatou@eduplus.sn'))
    ON CONFLICT (matricule) DO NOTHING;

-- Insertion des cours
INSERT INTO cours (titre, description, credits, enseignant_id)
VALUES
    ('Introduction à Java', 'Bases de la programmation orientée objet avec Java', 3, (SELECT id FROM enseignants WHERE user_id = (SELECT id FROM users WHERE email = 'moussa@eduplus.sn'))),
    ('Base de données avancées', 'SQL avancé, optimisation et NoSQL', 4, (SELECT id FROM enseignants WHERE user_id = (SELECT id FROM users WHERE email = 'moussa@eduplus.sn'))),
    ('Algèbre linéaire', 'Matrices, vecteurs et applications', 3, (SELECT id FROM enseignants WHERE user_id = (SELECT id FROM users WHERE email = 'fatou.ndiaye@eduplus.sn')))
    ON CONFLICT DO NOTHING;

-- Insertion des inscriptions
INSERT INTO inscriptions (date_inscription, statut, etudiant_id, cours_id)
VALUES
    (CURRENT_DATE, 'ACTIF', (SELECT id FROM etudiants WHERE matricule = 'IPD2024001'), (SELECT id FROM cours WHERE titre = 'Introduction à Java')),
    (CURRENT_DATE, 'ACTIF', (SELECT id FROM etudiants WHERE matricule = 'IPD2024001'), (SELECT id FROM cours WHERE titre = 'Base de données avancées')),
    (CURRENT_DATE, 'ACTIF', (SELECT id FROM etudiants WHERE matricule = 'IPD2024002'), (SELECT id FROM cours WHERE titre = 'Introduction à Java')),
    (CURRENT_DATE, 'ACTIF', (SELECT id FROM etudiants WHERE matricule = 'IPD2024003'), (SELECT id FROM cours WHERE titre = 'Algèbre linéaire')),
    (CURRENT_DATE, 'ACTIF', (SELECT id FROM etudiants WHERE matricule = 'IPD2024004'), (SELECT id FROM cours WHERE titre = 'Base de données avancées')),
    (CURRENT_DATE, 'ACTIF', (SELECT id FROM etudiants WHERE matricule = 'IPD2024005'), (SELECT id FROM cours WHERE titre = 'Introduction à Java'))
    ON CONFLICT DO NOTHING;