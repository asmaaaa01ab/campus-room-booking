# Journal de bord

- Agent choisi : OpenCode (pour toute l'équipe)
- Modèle : DeepSeek V4.1 Flash Free (gratuit), variante Default
- Java : 21 (pom.xml, CI GitHub Actions et machines)
- Tracker : GitHub Issues

| Date | Qui | Étape / ticket | Durée | Ce qui s'est mal passé |
|------|-----|----------------|-------|------------------------|
| 2026-12-12 | Asmae | E0 - Installation d'OpenCode | ? | Commande opencode introuvable : PATH non configuré. Corrigé dans ~/.bashrc |
| 2026-12-12 | Asmae | E0 - Connexion du modèle | ? | DeepSeek officiel choisi par erreur (clé API, payant). Remplacé par DeepSeek V4.1 Flash Free via /models |
| 2026-12-12 | Asmae | E0 - Installation des skills | ? | npx introuvable : Node.js non installé. Installé Node.js LTS puis npx skills@latest add mattpocock/skills |
| 2026-12-12 | Asmae | E0 - @setup-matt-pocock-skills | ? | RAS. GitHub Issues, labels par défaut conservés |
| 2026-12-12 | Asmae | E0 - Projet Spring Boot + CI | 6m49s | CI en Java 25 corrigée en 21. spring-boot:run a échoué : port 8080 déjà utilisé |
| 2026-12-13 | Asmae | E1 - Warm-up | 5m25s (agent) | L'agent a décidé seul : créneaux libres, pas de rôles, pas d'annulation, 3 salles en dur |
| 2026-12-13 | Asmae | E1 - Grilling | 23 min agent + réflexion | L'agent avait ajouté comptes et mots de passe, hors périmètre : rouvert et remplacé par un sélecteur d'utilisateur (ADR 0021 à 0024) |
| 2026-12-14 | Asmae | E3 - Tickets | ? | 7 tickets tracer-bullet (#13 à #19) créés depuis la spec #12 |
| 2026-12-14 | Asmae | #13 Walking skeleton (PR #20) | ~20 min agent + réflexion | Port 8080 déjà utilisé sur la machine, essai fait sur 8081. 7 tests, relectures Standards et Spec par l'agent |
| 2026-12-14 | Asmae | #14 Book a Free Slot | 26 min agent + réflexion | RAS, 8 cycles rouge/vert, une seule règle par ticket respectée |
| 2026-12-14 | Asmae | #15 Conflit refusé en base | 23 min agent + réflexion | RAS, 22 tests, contrainte d'unicité sur Room + date + Slot, service transactionnel |
| 2026-12-14 | Asmae | #16 Réserver à l'avance (PR #23) | ? | RAS, 40 tests, règle par règle en TDD, horizon 14 jours, Building hours 08:00–20:00 tous les jours, plafond 3 h, refus en anglais |
| 2026-12-14 | Asmae | #17 Salles restreintes | 11 min agent + réflexion | 403 GET et POST, tests HTTP seulement, 45 tests |
| 2026-12-15 | Asmae | #18 Annulation par le propriétaire | ? | RAS, 55 tests, 403 pour un autre User, 409 si le Booking a commencé ou est déjà annulé, Slots libérés pour le Day grid, aucune action d'édition ou de déplacement |
| 2026-12-15 | Asmae | #19 Dates passées et mes Bookings | ? | RAS, 61 tests, Day grid en lecture seule avec bandeau, My Bookings groupé Upcoming/Past, annulées marquées, chaque entrée vers sa confirmation |
| 2026-12-15 | Asmae | Demande de changement : grilling (session-2) | ? | La demande du client était floue (limiter les réservations par personne) : 8 questions, ADR-0025, 2 termes de glossaire |
| 2026-12-15 | Asmae | #27 Booking Limit | 12 min agent + réflexion | Test du verrou sur H2 fichier : échoue sans @Lock, passe avec. Aucun ancien test modifié |
| 2026-12-14 | Asmae | E2 - Spec (issue #12) | ? | RAS : 6 user stories, spec relue avant les tickets. Label ready-for-agent retiré à la main de la spec |
