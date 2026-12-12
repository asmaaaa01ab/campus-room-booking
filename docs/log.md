\# Journal de bord



\- Agent choisi : OpenCode (pour toute l'équipe)

\- Modèle : DeepSeek V4.1 Flash Free (gratuit), variante Default

\- Java : 21 (pom.xml, CI GitHub Actions et machines)

\- Tracker : GitHub Issues



| Date | Qui | Étape / ticket | Durée | Ce qui s'est mal passé |

|------|-----|----------------|-------|------------------------|

| 2026-12-12 | Asmae | E0 - Installation d'OpenCode | ? | Commande opencode introuvable : PATH non configuré. Corrigé en ajoutant le dossier dans \~/.bashrc |

| 2026-12-12 | Asmae | E0 - Connexion du modèle | ? | Choisi par erreur le DeepSeek officiel (clé API, payant). Remplacé par le modèle gratuit DeepSeek V4.1 Flash Free via /models |

| 2026-12-12 | Asmae | E0 - Installation des skills | ? | npx introuvable : Node.js n'était pas installé. Installé Node.js LTS, puis npx skills@latest add mattpocock/skills |

| 2026-12-12 | Asmae | E0 - @setup-matt-pocock-skills | ? | RAS. GitHub Issues, labels par défaut conservés |

| 2026-12-12 | Asmae | E0 - Projet Spring Boot + CI | 6m49s | L'agent avait mis Java 25 dans la CI alors que le projet vise Java 21 : corrigé en 21. spring-boot:run a échoué car le port 8080 était déjà utilisé |

