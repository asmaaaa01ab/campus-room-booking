# Warm-up : décisions prises par l'agent sans demander

Prompt donné : "Build a page to book a room" (aucune précision).
Agent : OpenCode, DeepSeek V4.1 Flash Free, 5m25s.

| Sujet | Décision de l'agent | Ce que disait le brief |
|-------|---------------------|------------------------|
| Créneaux | Début et fin libres, à la minute, pas de créneaux fixes | Rien de précis |
| Durée | Ni minimum ni maximum | Rien |
| Horaires | Aucune heure d'ouverture (00:00 à 23:59) | Rien |
| Jours | Une réservation tient dans une seule journée | Rien |
| Dates | Aujourd'hui ou plus tard, sans limite. Heures passées du jour acceptées | Rien |
| Qui réserve | Nom en texte libre, pas de comptes, pas de rôles | students and staff |
| Salles | 3 salles en dur (Ada Lovelace 101, Turing 201, Hopper 303), nom et capacité | rooms on campus |
| Salles spéciales | Ignorées | Some rooms are special |
| Capacité | Affichée mais jamais vérifiée | Rien |
| Conflits | Chevauchement refusé, bout à bout accepté | double-booked |
| Annulation | Non faite (ni modification) | cancel if plans change |
| Voir le libre | Non fait, aucune liste des réservations | see what is free |
| Interface | Pages en anglais, / redirige vers le formulaire | easy to use |
| Vocabulaire | Termes inventés : Room, Booking, bookedBy, time slot | Rien |
