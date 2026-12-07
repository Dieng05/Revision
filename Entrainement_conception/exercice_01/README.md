# Exercice 01 — La médiathèque du quartier

Durée conseillée : **1 h 30**. Niveau : ★★☆

## Le besoin

La médiathèque de Grand-Yoff veut gérer ses **emprunts**.

1. Le catalogue contient des **livres** (code, titre, auteur), des **DVD** (code, titre, durée en minutes) et des **magazines** (code, titre, numéro).
2. Les livres et les DVD peuvent être **empruntés**. Les magazines se lisent **sur place** et ne sortent jamais.
3. Chaque adhérent a un **abonnement** :

   | Abonnement | Emprunts simultanés max | Durée d'emprunt |
   |---|---|---|
   | DECOUVERTE | 2 | 14 jours |
   | STANDARD | 5 | 21 jours |
   | PREMIUM | 10 | 30 jours |

4. Un **DVD** ne sort jamais plus de **7 jours**, quel que soit l'abonnement. Un **livre** suit la durée de l'abonnement.
5. Un adhérent **ne peut pas emprunter** s'il a atteint son maximum **ou** s'il a **au moins un emprunt en retard**.
6. Au retour, on paie une **pénalité** par jour de retard : **0,20 €** pour un livre, **0,50 €** pour un DVD.
7. Un adhérent peut **changer d'abonnement** en cours d'année **sans être recréé**. Ses emprunts déjà en cours **gardent** leur date de retour prévue.
8. Deux documents ne peuvent pas avoir le **même code**. Un code vide ou un DVD de durée ≤ 0 est refusé dès la création.

## Contraintes de conception

- **Aucune `open class`** : uniquement des interfaces et de la **composition**.
- **Le type protège** : une méthode qui ne doit recevoir qu'un document empruntable prend un `Empruntable`, pas un `Document`. Un magazine ne doit pas pouvoir être passé à `Emprunt(...)` : **le compilateur doit refuser**.
- Dans `Mediatheque`, **aucun** `is Livre`, `is Dvd` ni `when` sur le type : chaque document **connaît ses propres règles** (polymorphisme). `as? Empruntable` est autorisé.
- **Aucune boucle `for` / `while`** : seulement des boucles fonctionnelles.
- Erreurs : `require` pour un **argument** invalide (→ `IllegalArgumentException`), `check` pour un **état** interdit (→ `IllegalStateException`).

## Travail demandé

### Partie 1 — Conception sur papier (20 min, **avant** d'ouvrir `Mediatheque.kt`)

1. Listez les **classes** et **interfaces** dont vous avez besoin.
2. Pour chaque règle 1 à 8, indiquez **quelle classe** en est responsable.
3. Dessinez le **diagramme de classes** (réalisations en pointillés, compositions avec ◆).
4. Répondez en 3 lignes chacune :
   - Pourquoi `AdherentPremium : Adherent` (héritage) est une **mauvaise** idée ici ? (règle 7)
   - Pourquoi `Magazine` n'implémente-t-il **pas** `Empruntable`, au lieu de lancer une exception dans `dureeMaxJours` ?
   - Pourquoi calculer `retourPrevu` **une seule fois** à l'emprunt plutôt qu'avec un `get()` ?

### Partie 2 — Comparer avec le squelette

Ouvrez `src/main/kotlin/.../Mediatheque.kt`. Comparez avec votre diagramme et notez les différences. Les signatures sont imposées pour que les tests compilent.

### Partie 3 — Diagramme de séquence

Scénario : Awa (DECOUVERTE) emprunte le DVD `D1` le 05/01, puis le rend le 16/01. Messages attendus : `emprunter` → `chercher` → `estDisponible` → `peutEmprunter` → `dureeMaxJours` → création de l'`Emprunt` ; puis `rendre` → `cloturer` → `joursDeRetard` → `penaliteParJour`.

### Partie 4 — Code Kotlin

Remplacez les `TODO()` **dans cet ordre**, en lançant `mvn test` après chaque étape :

1. `Livre` et `Dvd` (blocs `init`, durées, pénalités)
2. `Emprunt` (`enCours`, `estEnRetard`, `joursDeRetard`, `cloturer`)
3. `Mediatheque.ajouter`, `chercher`, `empruntsEnCours`, `empruntsDe`
4. `estDisponible`, `peutEmprunter`
5. `emprunter`, `rendre`
6. `enRetard`, `disponibles`, `adherentsEnRetard`, `toutEstRendu`

Objectif : les **17 tests** de `MediathequeTest` au vert. Lancez ensuite `Main.kt`.

### Partie 5 — Vos tests (`MesTestsTest.kt`)

Écrivez **5 tests** de plus :

1. Un adhérent STANDARD peut avoir 5 emprunts, le 6ᵉ est refusé (`assertFailsWith`, vérifiez le **message**).
2. Après avoir rendu son document en retard, l'adhérent peut **de nouveau** emprunter.
3. `joursDeRetard` ne renvoie **jamais** une valeur négative (retour en avance).
4. Clôturer **deux fois** le même emprunt lève une `IllegalStateException`.
5. `adherentsEnRetard` ne contient **pas de doublon** quand un adhérent a deux retards.

### Partie 6 — Évolution (bonus)

On ajoute les **jeux de société** : empruntables 10 jours maximum, pénalité de 1 € par jour. Combien de fichiers **existants** devez-vous modifier ? Si la réponse n'est pas « zéro », votre conception peut être améliorée.

## Lancer

```bash
mvn test
```

Au départ, la plupart des tests sont **rouges** (`NotImplementedError` à cause des `TODO()`) : c'est normal.

## Barème indicatif (sur 20)

| Partie | Points |
|---|---|
| Conception papier + réponses | 5 |
| Diagramme de séquence | 2 |
| Code (17 tests verts, contraintes respectées) | 8 |
| Vos 5 tests | 4 |
| Bonus évolution | 1 |
