# Exercice 07 — Bornes de recharge pour véhicules électriques (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

L'opérateur **VoltCity** exploite 2 000 bornes de recharge à Lyon, Dakar et Casablanca. Une borne réagit à des **événements** : un usager réserve, branche son câble, débranche ; un technicien signale une panne, met la borne en maintenance, la répare.

La **même action** n'a pas du tout le même effet selon la situation de la borne :

| Action | Disponible | Réservée | En charge | En panne | Maintenance |
|---|---|---|---|---|---|
| `reserver` | réserve | refus | refus | refus | refus |
| `brancher` | démarre | démarre si bon badge | refus | refus | refus |
| `debrancher` | rien | rien | facture | rien | rien |
| voyant | vert | bleu | bleu clignotant | rouge | orange |

Le code de départ (`Borne.kt`) range la situation dans un `enum` et chaque méthode contient son propre `when (etat)`. Il y a **six** `when` qui doivent rester cohérents entre eux. Lors d'un correctif urgent, quelqu'un a copié la branche `DISPONIBLE` dans `EN_PANNE` : on peut désormais **réserver une borne en panne**.

## Nouvelles exigences

1. Nouvelle situation **« Charge terminée »** : la batterie est pleine, mais le véhicule est encore branché. Au-delà de 10 minutes, des **frais d'occupation** de 0,10 €/min s'ajoutent. Le voyant est vert clignotant.
2. Une réservation **expire** au bout de 15 minutes : la borne redevient disponible. L'heure doit être **injectable** pour les tests.
3. Une panne pendant une charge doit **facturer** l'énergie déjà délivrée.
4. Ajouter une nouvelle situation ne doit modifier **que** les situations qui peuvent y mener, et pas toutes les méthodes de `Borne`.
5. Il doit être **impossible** à un code extérieur de forcer la situation de la borne (aujourd'hui `etat` a un setter public).
6. Chaque transition doit être **journalisée** à un seul endroit.

## Pièges (lisez bien)

- Le diagramme de classes de la solution ressemble **beaucoup** à celui d'un autre patron où l'on injecte un algorithme. La différence : **qui** décide du changement ? Ici, ce n'est pas le code client qui choisit un comportement, c'est l'objet qui en **change lui-même** au fil des événements.
- Le voyant change de couleur et un écran de supervision pourrait vouloir être prévenu. C'est un besoin **secondaire** : il ne doit pas guider votre choix principal.
- Un `enum` Kotlin peut porter des méthodes abstraites. Est-ce une implémentation acceptable du patron ? Discutez les limites (données propres à une situation, comme l'heure de début de réservation).

## Travail demandé

1. **Analyse du code de départ**
   - Listez au moins **cinq** limites (cohérence des `when`, ouvert/fermé, setter public, transitions illégales, testabilité…).
   - Dessinez le **diagramme d'états-transitions** UML complet, **y compris** la nouvelle situation « Charge terminée » et l'expiration.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive de l'énoncé.
   - Écartez **deux** autres patrons, dont celui évoqué dans le premier piège.
   - Nommez les participants et associez chacun à une classe de votre solution.
   - Qui déclenche les transitions : la borne ou les situations elles-mêmes ? Justifiez votre choix.
3. **Conception**
   - **Diagramme de classes** complet.
   - **Diagramme de séquence** : réserver → brancher → panne pendant la charge → réparer.
4. **Implémentation en Kotlin**
   - Plus aucun `when` sur la situation dans `Borne`.
   - Les opérations **renvoient** des valeurs : pas de `println`.
5. **Extension** : ajoutez « Charge terminée » et l'expiration. Listez précisément les fichiers que vous avez dû toucher.
6. **Synthèse** : en 5 lignes, quand un simple `enum` + `when` reste-t-il préférable à ce patron ?

## Tests à écrire

- Adaptez les tests fournis. Les tests `BUG ACTUEL` et `DEFAUT ACTUEL` doivent être **inversés**.
- Testez **chaque case** du tableau du contexte (5 situations × 3 actions + voyant). Un test paramétré est bienvenu.
- Expiration : réservation à 10 h 00, tentative de branchement à 10 h 16 par le même badge → refus, borne disponible.
- Frais d'occupation : 25 minutes en « Charge terminée » → 1,50 € de frais.
- Vérifiez qu'aucun code de test ne peut écrire `borne.etat = ...`.

## Lancer le projet

```bash
mvn test
```

## Barème indicatif (sur 20)

| Partie | Points |
|---|---|
| Analyse + diagramme d'états + identification | 4 |
| Diagramme de classes | 4 |
| Diagramme de séquence | 2 |
| Code Kotlin | 6 |
| Tests | 4 |
