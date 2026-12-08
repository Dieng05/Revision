# Exercice 5 – Réservation de salles

**Niveau** : moyen/difficile – **Durée** : 2 h 30
**Notions** : règles métier, `LocalDateTime`, détection de chevauchement, `sealed class` pour les résultats, `Set` et filtres combinés.

## Contexte

Une entreprise réserve des salles de réunion. Une salle ne peut pas être réservée deux fois
sur des créneaux qui se chevauchent. Les erreurs métier ne sont **pas** des exceptions :
elles sont renvoyées sous forme de résultat.

---

## 1. Conception

Livrables : un **diagramme de classes** et un **diagramme de séquence** (PlantUML, outil UML ou papier).

### Diagramme de classes à produire

Diagramme de classes avec au minimum :

- `enum class Equipement` : PROJECTEUR, VISIO, TABLEAU_BLANC, ECRAN_TACTILE
- `Salle` (data class) : nom, capacite, equipements: `Set<Equipement>`
- `Creneau` (data class) : debut, fin (`LocalDateTime`) + méthode `chevauche(autre: Creneau): Boolean`
- `Reservation` (data class) : id, salle, organisateur, creneau, participants
- `sealed class ResultatReservation` :
  - `Succes(reservation)`
  - `Echec(raison: RaisonEchec)`
- `enum class RaisonEchec` : SALLE_INCONNUE, CRENEAU_INVALIDE, CAPACITE_DEPASSEE, SALLE_OCCUPEE
- `GestionnaireReservations`

Questions :
1. Deux créneaux [10h–11h] et [11h–12h] se chevauchent-ils ? Écris la condition de chevauchement.
2. Où vérifier que `debut < fin` : dans le constructeur de `Creneau` (`init { require(...) }`) ou dans le gestionnaire ? Conséquences ?
3. Avantage d'un `ResultatReservation` par rapport à une exception ?

### Diagramme de séquence à produire
Scénario : **`Main` appelle `gestionnaire.reserver(nomSalle, organisateur, creneau, participants)`**.
- Participants : `Main`, `GestionnaireReservations`, `Salle`, `Creneau`, `Reservation`
- Montrer les vérifications dans l'ordre (salle, créneau, capacité, puis **`loop`** sur les réservations existantes avec `chevauche`).
- Fragment **`alt`** avec chaque `Echec(...)` et le `Succes(reservation)` final.

---

## 2. Implémentation (`src/main/kotlin/ex5_reservation/`)

Fichiers attendus : `Equipement.kt`, `Salle.kt`, `Creneau.kt`, `Reservation.kt`, `ResultatReservation.kt`, `GestionnaireReservations.kt`.

| Méthode | Comportement |
|---|---|
| `ajouterSalle(salle)` | nom unique |
| `reserver(nomSalle, organisateur, creneau, participants): ResultatReservation` | vérifie dans l'ordre : salle connue, créneau valide, capacité, disponibilité |
| `annuler(idReservation): Boolean` | `true` si annulée, `false` si inconnue |
| `sallesLibres(creneau, minPlaces, equipements: Set<Equipement>): List<Salle>` | salles libres sur le créneau, avec assez de places et **tous** les équipements demandés, triées par capacité croissante |
| `planning(nomSalle, jour: LocalDate): List<Reservation>` | réservations du jour triées par heure de début |
| `tauxOccupation(nomSalle, jour: LocalDate): Double` | bonus : % des heures 8h–18h occupées |

L'`id` d'une réservation est généré automatiquement (compteur ou `UUID`).

---

## 3. Main (`src/main/kotlin/ex5_reservation/Main.kt`, à créer)

1. Créer 4 salles (capacités 4, 8, 12, 30 ; équipements variés).
2. Réserver la salle de 8 places de 9h à 10h30 → afficher le résultat.
3. Réserver la même salle de 10h à 11h → `Echec(SALLE_OCCUPEE)`.
4. Réserver la même salle de 10h30 à 11h30 → `Succes` (pas de chevauchement).
5. Réserver la salle de 4 places pour 6 personnes → `Echec(CAPACITE_DEPASSEE)`.
6. Chercher les salles libres de 10h à 11h pour 6 personnes avec VISIO.
7. Afficher le planning de la journée pour la salle de 8 places.
8. Annuler une réservation et réafficher le planning.

Utiliser un `when (resultat)` pour afficher les résultats :
```
✔ Réservation #1 : Salle Mars, 09:00–10:30, Alice (5 pers.)
✘ Échec : SALLE_OCCUPEE
```

---

## 4. Tests unitaires (`src/test/kotlin/ex5_reservation/`)

Fichiers : `CreneauTest.kt`, `GestionnaireReservationsTest.kt`. Au moins **14 tests** :

**Creneau**
1. créneaux disjoints → ne se chevauchent pas
2. créneaux qui se touchent (10h–11h / 11h–12h) → ne se chevauchent pas
3. créneau inclus dans un autre → se chevauchent
4. chevauchement partiel → se chevauchent
5. `chevauche` est symétrique (a.chevauche(b) == b.chevauche(a))

**Gestionnaire**
6. réservation valide → `Succes`
7. salle inconnue → `Echec(SALLE_INCONNUE)`
8. début après la fin → `Echec(CRENEAU_INVALIDE)` (ou exception à la création, selon ta conception)
9. trop de participants → `Echec(CAPACITE_DEPASSEE)`
10. chevauchement → `Echec(SALLE_OCCUPEE)`
11. même créneau dans une autre salle → `Succes`
12. annuler puis réserver le même créneau → `Succes`
13. annuler un id inconnu → `false`
14. `sallesLibres` filtre par capacité, équipements et disponibilité
15. `planning` ne renvoie que les réservations du jour, triées

**Astuce** : crée une fonction d'aide dans le test :
```kotlin
private fun h(heure: Int, minute: Int = 0) =
    LocalDateTime.of(2026, 1, 15, heure, minute)
```

---

## Auto-évaluation

- [ ] Mes diagrammes de classes et de séquence correspondent à mon code

- [ ] La règle de chevauchement est écrite **une seule fois** (dans `Creneau`)
- [ ] Mon `when` sur `ResultatReservation` n'a pas de `else`
- [ ] Les tests couvrent les cas limites (créneaux qui se touchent)
