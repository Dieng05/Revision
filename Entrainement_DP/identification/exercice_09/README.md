# Exercice 09 — Devis de rénovation par lots (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

L'entreprise de bâtiment **BatiSahel** produit des **devis de rénovation**. Un devis se découpe en **lots** (gros œuvre, second œuvre…), un lot peut contenir des **tâches** et des **sous-lots**, et ainsi de suite. Chaque tâche a un coût HT et une durée en jours.

Le code de départ (`Devis.kt`) fige la profondeur à 3 niveaux : `Projet > Lot > SousLot > Tache`. Chaque calcul (`coutTotal`, `dureeTotale`, `afficher`…) contient **trois boucles imbriquées** recopiées. Un stagiaire a ajouté `nombreTaches` et a **oublié** la boucle des sous-lots.

Les conducteurs de travaux se plaignent : sur un chantier d'immeuble, ils ont besoin de découper « Électricité » en « Étage 1 », « Étage 2 »… puis chaque étage en pièces. Impossible aujourd'hui.

## Nouvelles exigences

1. La profondeur doit être **illimitée** : un lot peut contenir des lots, qui contiennent des lots, etc.
2. Le code client (calcul, affichage, export) doit traiter une tâche et un lot **de la même manière**, sans tester leur type.
3. Un lot peut être marqué **« en parallèle »** : sa durée est alors le **maximum** des durées de ses enfants, au lieu de leur **somme**.
4. Une **remise** en pourcentage peut être posée sur n'importe quel lot : elle s'applique à **tout** son contenu.
5. Nouveau type d'élément : **« Forfait »** (par exemple « Nettoyage de fin de chantier : 800 €, 1 jour »). Il s'ajoute **sans modifier** les calculs existants.
6. On doit pouvoir **déplacer** un sous-lot entier d'un lot à un autre en une seule opération.

## Pièges (lisez bien)

- Un lot « enveloppe » d'autres éléments et a la même interface qu'eux. Un autre patron vu dans l'exercice 01 fait aussi cela. Mais ici, un lot contient **plusieurs** enfants, et on cherche à représenter une **hiérarchie partie-tout**, pas à **ajouter un comportement** à un objet.
- Les calculs « descendent » dans l'arbre. Ce n'est **pas** une chaîne où un seul maillon traiterait la demande : **tous** les éléments participent au résultat.
- Où placer `ajouter(enfant)` : dans l'interface commune (transparence) ou seulement dans les lots (sûreté) ? Il n'y a pas de réponse unique. Choisissez et justifiez avec le langage Kotlin.

## Travail demandé

1. **Analyse** : listez au moins **cinq** limites du code de départ (profondeur figée, duplication des boucles, oubli possible, ouvert/fermé, tests de type…).
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Écartez **deux** autres patrons, dont celui du premier piège.
   - Nommez les participants (composant, feuille, composite, client) et associez-les à vos classes.
   - Expliquez le dilemme **transparence / sûreté** et votre choix.
3. **Conception**
   - **Diagramme de classes** complet. Montrez bien la relation récursive et sa multiplicité.
   - **Diagramme d'objets** du projet d'exemple des tests, après ajout d'un niveau supplémentaire.
   - **Diagramme de séquence** : calcul du coût d'un lot qui contient une tâche et un sous-lot de deux tâches.
4. **Implémentation en Kotlin**
   - Plus aucun `is Tache` / `is Lot` dans le code client.
   - Un élément ne doit pas pouvoir être ajouté **deux fois**, ni être ajouté **à lui-même** (cycle).
5. **Extension** : ajoutez le Forfait et le lot « en parallèle » sans modifier les autres classes.
6. **Synthèse** : en 5 lignes, comment parcourir l'arbre pour produire **plusieurs** exports (PDF, CSV, JSON) sans ajouter une méthode par format dans chaque classe ? Citez le patron qui répond à ce besoin.

## Tests à écrire

- Adaptez les tests fournis. Le test `BUG ACTUEL` doit être **corrigé** (5 tâches).
- Un arbre de **5 niveaux** : coût, durée, nombre de tâches, affichage.
- Lot en parallèle contenant des enfants de 3, 7 et 4 jours → 7 jours.
- Remise de 10 % sur un lot qui contient lui-même un sous-lot avec 5 % de remise : vérifiez le cumul.
- Lot vide, tâche seule à la racine.
- Ajout d'un lot dans lui-même, ou dans l'un de ses descendants → exception.

## Lancer le projet

```bash
mvn test
```

## Barème indicatif (sur 20)

| Partie | Points |
|---|---|
| Analyse + identification + justification | 4 |
| Diagrammes de classes et d'objets | 4 |
| Diagramme de séquence | 2 |
| Code Kotlin | 6 |
| Tests | 4 |
