# Exercice 02 — Épicerie en ligne « Marché Sandaga Express » (difficile)

Durée conseillée : **4 h**. Niveau : ★★★★

> **Aucun squelette.** Le dossier `src/main` est vide. Ce sont **les tests** qui fixent le contrat : à vous de **déduire** les types, leurs relations et leurs signatures en les lisant, puis de les écrire.

## Le besoin

Une épicerie en ligne livre à domicile. Le système gère les **produits**, le **panier**, les **promotions**, la **livraison**, le **stock** et le **cycle de vie des commandes**.

### R1 — L'argent
- Un montant se compte en **centimes** (`Long`). **Jamais de `Double`** pour de l'argent.
- Un montant n'est **jamais négatif** : la création d'un montant négatif est refusée, et une soustraction s'arrête à zéro.
- On peut additionner, multiplier par une quantité, prendre un pourcentage (arrondi au centime **inférieur**), comparer et afficher (`19,99 €`).
- Le type doit coûter **aussi peu qu'un `Long`** à l'exécution, sans être confondu avec un `Long` quelconque.

### R2 — Le catalogue
- Un produit a un **SKU** au format `AAA-999`, un nom, un prix, une **catégorie** (FRAIS, EPICERIE, BOISSON, HYGIENE) et un poids en grammes.
- Un SKU invalide, un nom vide ou un poids ≤ 0 sont refusés **à la création**.

### R3 — Le panier
- Le panier est **immuable** : `ajouter` et `retirer` renvoient un **nouveau** panier.
- Ajouter un produit déjà présent **augmente la quantité** de sa ligne (pas de doublon).
- Le panier fournit son sous-total et son poids total.

### R4 — Les promotions
Elles s'**assemblent** comme des briques :

| Promotion | Règle |
|---|---|
| Pourcentage sur une catégorie | `p %` du total des lignes de la catégorie (1 ≤ p ≤ 100) |
| Lot offert | « 3 achetés dont 1 offert » : seuls les lots **complets** comptent |
| Remise à partir d'un seuil | `x €` dès que le sous-total atteint le seuil |
| **Cumul** de promotions | somme des remises |
| **Meilleure** promotion | la plus forte remise (zéro s'il n'y en a aucune) |
| **Plafond** | une promotion limitée à un montant maximum |

On doit pouvoir écrire une promotion **ponctuelle** sous forme de **lambda**, sans créer de classe.

### R5 — La livraison et le ticket
- Livraison standard : **2,99 €** plus **0,50 €** par kilo **entamé**. Elle est **gratuite** dès **30 €** *après remise*.
- La remise ne dépasse **jamais** le sous-total.
- Le ticket donne : sous-total, remise, livraison et total.

### R6 — Le stock
- Le stock distingue le **physique** (en rayon) et le **disponible** (physique moins les réservations).
- Une réservation est **tout ou rien** : si une seule ligne pose problème, **rien** n'est réservé, et **toutes** les erreurs sont rapportées, pas seulement la première.
- Une réservation peut être **libérée** (le stock revient) ou **confirmée** (le stock physique sort). Libérer ou confirmer deux fois est une erreur.
- On veut pouvoir **journaliser** les réservations **sans modifier** la classe d'inventaire et **sans héritage** : délégation Kotlin `by`.

### R7 — Les erreurs métier
- Les erreurs prévisibles (stock insuffisant, produit inconnu, panier vide, mauvais montant, transition interdite) **ne sont pas des exceptions** : on renvoie un **résultat** qui est soit un succès portant une valeur, soit un échec portant la liste des erreurs.
- Le résultat est **générique** et **covariant** : un `Resultat<String>` est un `Resultat<Any>`, et un échec convient à **n'importe quel** type de résultat.
- On peut enchaîner des résultats avec `map` et `flatMap` (un échec traverse la chaîne sans être touché).
- Les **exceptions** restent réservées aux **bugs de programmation** (`require` / `check`).

### R8 — La commande
```
Brouillon ──valider──▶ Validee ──payer──▶ Payee ──expedier──▶ Expediee
    │                     │                 │
    └──annuler──▶ Annulee ◀──annuler────────┘
```
- **valider** : panier non vide, réserve le stock, calcule le ticket.
- **payer** : le montant doit être **exactement** le total du ticket.
- **expedier** : confirme le stock et enregistre un numéro de suivi (non vide).
- **annuler** : libère le stock s'il était réservé ; **rembourse** le total seulement si la commande était payée. Impossible une fois expédiée ou déjà annulée.
- Toute autre transition renvoie une erreur `TransitionInterdite(<nom de l'état>, <action>)`.

### R9 — Les rapports
Sur les commandes **encaissées** (payées ou expédiées) seulement : chiffre d'affaires par catégorie et top N des produits (par quantité, puis par nom en cas d'égalité). Sur toutes les commandes : taux d'annulation.

## Contraintes (notées)

| # | Contrainte |
|---|---|
| C1 | **Aucune** `open class` ni `abstract class`. Interfaces, `sealed`, composition, délégation `by`. |
| C2 | **Aucune** boucle `for` / `while`. Uniquement : `map`, `filter`, `filterNot`, `any`, `all`, `none`, `count`, `firstOrNull`, `mapNotNull`, `sumOf`, `fold`, `groupBy`, `mapValues`, `associate`, `sortedWith`, `take`, `maxOfOrNull`… |
| C3 | **Aucun** `!!` dans le code principal. |
| C4 | Les `when` sur un type `sealed` sont **exhaustifs sans `else`** : ajouter un état doit faire **échouer la compilation** aux bons endroits. |
| C5 | Aucun attribut `var` public modifiable de l'extérieur (`private set` au besoin). |
| C6 | Chaque règle métier est écrite **une seule fois** (où est calculé le « kilo entamé » ? où est le plancher à zéro ?). |

## Travail demandé

### Partie 1 — Lire les tests et concevoir (45 min, sur papier)
1. Lisez **tous** les fichiers de test (`src/test` et `tests_a_activer/`). Pour chacun, notez les types, constructeurs, propriétés et méthodes qu'il utilise.
2. Faites le **diagramme de classes** complet : interfaces, `sealed`, `value class`, `enum`, composition ◆, délégation.
3. Répondez (5 lignes max chacune) :
   - a. Pourquoi une `value class` pour `Argent` et `Sku`, plutôt qu'un `Long` et un `String` ?
   - b. `Cumul`, `Meilleure` et `Plafond` **sont** des promotions **et contiennent** des promotions. À quel patron cela vous fait-il penser ? Et `Plafond` seul ?
   - c. Pourquoi `Echec` hérite-t-il de `Resultat<Nothing>` ? Que se passerait-il sans le `out` ?
   - d. `InventaireJournalise` : qu'apporte `by cible` par rapport à l'héritage ? Écrivez ce que vous auriez dû taper sans `by`.
   - e. Pourquoi le stock insuffisant est-il un `Resultat.Echec` alors que libérer deux fois est une `IllegalStateException` ?

### Partie 2 — Diagramme de séquence
Scénario : une commande est validée (réservation, puis ticket avec promotion et livraison), payée, puis annulée.

### Partie 3 — Implémentation, étape par étape
`src/test` ne contient au départ que l'**étape 1**. Le projet **ne compile pas** tant que vous n'avez pas écrit les types qu'elle utilise : c'est voulu.

| Étape | Tests à déplacer de `tests_a_activer/` vers `src/test/kotlin/com/revision/conception/exercice02/` | Thème |
|---|---|---|
| 1 | *(déjà en place)* `Etape1ArgentTest.kt` | `Argent`, `Sku`, `somme()` |
| 2 | `Donnees.kt` + `Etape2PanierTest.kt` | `Produit`, `Ligne`, `Panier` |
| 3 | `Etape3PromotionTest.kt` | promotions, livraison, `Caisse`, `Ticket` |
| 4 | `Etape4InventaireTest.kt` | `Resultat`, `Erreur`, `Inventaire`, délégation |
| 5 | `Etape5CommandeTest.kt` | `EtatCommande`, `Commande` |
| 6 | `Etape6RapportTest.kt` | `Rapport` |

À chaque étape : déplacez le fichier, faites compiler, faites passer au vert, **puis** passez à la suivante. Objectif final : **45 tests verts**.

Les tests ne doivent **pas** être modifiés. S'ils ne compilent pas, c'est votre conception qui ne respecte pas le contrat.

### Partie 4 — Vos tests (fichier `MesTestsTest.kt` à créer)
Au moins **8 tests** de plus, dont :
1. `Plafond(Meilleure(...), ...)` : composition sur **trois** niveaux.
2. Deux commandes qui se disputent le **dernier** article : la seconde échoue, et réussit après l'annulation de la première.
3. Une commande dont la remise rend la livraison **payante** (le sous-total dépasse 30 € mais pas le montant après remise).
4. Payer **deux fois** la même commande.
5. Un panier de **999 g**, **1 000 g** et **1 001 g** (kilo entamé : 1, 1 et 2 kg facturés).
6. `topProduits` avec `n` plus grand que le nombre de produits.
7. Un `InventaireJournalise` passé à une `Commande` : le journal contient la réservation.
8. Un test qui prouve l'**immuabilité** du panier contenu dans une commande.

### Partie 5 — Évolutions (à concevoir **avant** de coder)
Pour chacune : quels fichiers **créez-vous**, lesquels **modifiez-vous** ? Si vous modifiez plus d'un fichier existant pour une seule évolution, justifiez-le.
1. Une promotion « **2ᵉ article à -50 %** » sur un SKU.
2. Une livraison **express** : 6,99 € fixe, jamais gratuite.
3. Un nouvel état **`EnPreparation`** entre `Payee` et `Expediee`. Grâce à C4, le compilateur vous indique tous les endroits à revoir : listez-les.
4. Un **historique** des états de chaque commande, sans toucher à la logique des transitions.

## Lancer

```bash
mvn test
```

## Barème indicatif (sur 20)

| Partie | Points |
|---|---|
| Diagramme de classes + réponses a à e | 5 |
| Diagramme de séquence | 2 |
| Code : 45 tests verts | 6 |
| Respect des contraintes C1 à C6 | 2 |
| Vos 8 tests | 3 |
| Évolutions | 2 |
