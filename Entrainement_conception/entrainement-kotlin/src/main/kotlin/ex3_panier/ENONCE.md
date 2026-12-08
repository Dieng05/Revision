# Exercice 3 – Panier e-commerce

**Niveau** : moyen – **Durée** : 2 h
**Notions** : composition, `sealed class`, `when` exhaustif, `sumOf`, `groupBy`, immutabilité.

## Contexte

Un site e-commerce gère un panier de produits et applique des réductions.

---

## 1. Conception

Livrables : un **diagramme de classes** et un **diagramme de séquence** (PlantUML, outil UML ou papier).

### Diagramme de classes à produire

Diagramme de classes avec au minimum :

- `enum class Categorie` : LIVRE, ELECTRONIQUE, ALIMENTAIRE, VETEMENT
- `Produit` (data class) : id, nom, prixUnitaire, categorie
- `LignePanier` (data class) : produit, quantite, avec une propriété calculée `sousTotal`
- `Panier` : lignes + réductions appliquées
- `sealed class Reduction` avec 3 sous-classes :
  - `Pourcentage(taux: Double)` – sur tout le panier
  - `MontantFixe(montant: Double)` – sur tout le panier
  - `DeuxPourLePrixDUn(categorie: Categorie)` – dans la catégorie, 1 article sur 2 est gratuit (le moins cher en premier si plusieurs produits)

Questions :
1. Pourquoi une `sealed class` plutôt qu'une `interface` ici ? Quel avantage avec `when` ?
2. Où mettre le calcul d'une réduction : dans `Panier` (avec un `when`) ou dans chaque sous-classe (`abstract fun calculer`) ? Donne un avantage de chaque approche.
3. Ajouter deux fois le même produit : 2 lignes ou 1 ligne avec quantité 2 ?

### Diagramme de séquence à produire
Scénario : **`Main` appelle `panier.total()`** avec deux réductions appliquées.
- Participants : `Main`, `Panier`, `LignePanier`, `Reduction`
- Fragment **`loop`** sur les lignes pour le sous-total, puis **`loop`** sur les réductions dans l'ordre d'application.
- Montrer le plafonnement à 0 (fragment **`opt`** si le total est négatif).

---

## 2. Implémentation (`src/main/kotlin/ex3_panier/`)

Fichiers attendus : `Produit.kt`, `LignePanier.kt`, `Reduction.kt`, `Panier.kt`.

| Méthode | Comportement |
|---|---|
| `ajouter(produit, quantite = 1)` | si le produit est déjà présent, augmente la quantité ; quantité ≤ 0 → `IllegalArgumentException` |
| `retirer(produitId)` | retire la ligne ; inconnu → `NoSuchElementException` |
| `modifierQuantite(produitId, quantite)` | quantité 0 → retire la ligne |
| `sousTotal(): Double` | somme des lignes sans réduction |
| `appliquer(reduction: Reduction)` | ajoute une réduction (cumulables) |
| `montantReductions(): Double` | total des réductions |
| `total(): Double` | sous-total − réductions, **jamais négatif** (minimum 0) |
| `totalParCategorie(): Map<Categorie, Double>` | utilise `groupBy` |

Ordre d'application : d'abord `DeuxPourLePrixDUn`, puis `Pourcentage`, puis `MontantFixe`.

---

## 3. Main (`src/main/kotlin/ex3_panier/Main.kt`, à créer)

1. Créer 5 produits de catégories différentes (dont 2 LIVRE).
2. Ajouter au panier : livre A ×2, livre B ×1, un téléphone, un t-shirt.
3. Afficher chaque ligne (nom, quantité, sous-total) et le sous-total général.
4. Afficher le total par catégorie.
5. Appliquer `DeuxPourLePrixDUn(LIVRE)` → afficher le total.
6. Appliquer `Pourcentage(10.0)` → afficher le total.
7. Appliquer `MontantFixe(5000.0)` → afficher le total (doit être 0, pas négatif).

---

## 4. Tests unitaires (`src/test/kotlin/ex3_panier/`)

Fichiers : `PanierTest.kt`, `ReductionTest.kt`. Au moins **12 tests** :

**Panier**
1. panier vide → total 0
2. ajouter un produit → sous-total = prix × quantité
3. ajouter deux fois le même produit → une seule ligne, quantités additionnées
4. quantité négative → `IllegalArgumentException`
5. retirer un produit inconnu → `NoSuchElementException`
6. `modifierQuantite(id, 0)` retire la ligne
7. `totalParCategorie` regroupe correctement

**Réductions**
8. `Pourcentage(10)` sur 100 € → total 90
9. `MontantFixe(20)` sur 100 € → total 80
10. `MontantFixe` supérieur au panier → total 0
11. `DeuxPourLePrixDUn(LIVRE)` avec 2 livres à 10 € → 10 € de réduction
12. `DeuxPourLePrixDUn(LIVRE)` avec 3 livres (10, 15, 20) → 10 € offert (le moins cher)
13. cumul `DeuxPourLePrixDUn` + `Pourcentage` dans le bon ordre

---

## Auto-évaluation

- [ ] Mes diagrammes de classes et de séquence correspondent à mon code

- [ ] Le `when` sur `Reduction` n'a pas de branche `else` (exhaustif grâce à `sealed`)
- [ ] Les lignes ne sont pas modifiables de l'extérieur
- [ ] Ajouter une 4ᵉ réduction : le compilateur me signale tous les endroits à modifier
