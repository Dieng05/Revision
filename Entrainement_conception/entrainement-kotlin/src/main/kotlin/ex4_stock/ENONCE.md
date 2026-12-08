# Exercice 4 – Gestion de stock (pattern Repository)

**Niveau** : moyen – **Durée** : 2 h
**Notions** : `interface`, pattern **Repository**, injection de dépendance par constructeur, séparation modèle / service, tests avec un faux repository.

## Contexte

Un entrepôt suit le stock de ses articles. Quand un article passe sous son seuil minimum,
une alerte est levée. Le stockage pourra plus tard être une base de données : le service
ne doit donc **pas dépendre** de la façon dont les données sont stockées.

---

## 1. Conception

Livrables : un **diagramme de classes** et un **diagramme de séquence** (PlantUML, outil UML ou papier).

### Diagramme de classes à produire

Diagramme de classes avec au minimum :

- `Article` (data class) : reference, nom, quantite, seuilMinimum
- `interface ArticleRepository` : `save`, `findByReference`, `findAll`, `delete`
- `InMemoryArticleRepository` : implémentation avec une `MutableMap`
- `MouvementStock` (data class) : reference, type (ENTREE/SORTIE), quantite, date
- `StockService` : logique métier, reçoit un `ArticleRepository` **dans son constructeur**
- `interface AlerteListener` (bonus) : `onSeuilAtteint(article)`

Questions :
1. Pourquoi `StockService` ne doit-il jamais écrire `InMemoryArticleRepository()` lui-même ?
2. `Article` est une `data class` immuable (`val quantite`) : comment « modifier » le stock ? (indice : `copy`)
3. Quelle couche lève l'erreur « stock insuffisant » : le repository ou le service ?

### Diagramme de séquence à produire
Scénario : **`Main` appelle `stockService.sortie(reference, quantite)`**.
- Participants : `Main`, `StockService`, `ArticleRepository`, `Article`, `AlerteListener`
- Montrer : `findByReference`, la vérification du stock, `copy(...)`, `save`, l'enregistrement du mouvement.
- Fragment **`alt`** : article introuvable / stock insuffisant / sortie OK.
- Fragment **`opt`** : appel de `onSeuilAtteint` si la quantité passe sous le seuil.

---

## 2. Implémentation (`src/main/kotlin/ex4_stock/`)

Fichiers attendus : `Article.kt`, `ArticleRepository.kt`, `InMemoryArticleRepository.kt`, `MouvementStock.kt`, `StockService.kt`, `Exceptions.kt`.

**StockService**

| Méthode | Comportement |
|---|---|
| `creerArticle(reference, nom, seuilMinimum)` | quantité initiale 0 ; référence existante → `IllegalArgumentException` |
| `entree(reference, quantite)` | ajoute au stock, enregistre un mouvement |
| `sortie(reference, quantite)` | retire du stock ; insuffisant → `StockInsuffisantException` ; si on passe sous le seuil → alerte |
| `aReapprovisionner(): List<Article>` | articles avec quantite < seuilMinimum, triés par manque décroissant |
| `mouvements(reference): List<MouvementStock>` | historique d'un article |
| `valeurStock(prix: Map<String, Double>): Double` | bonus |

Référence inconnue → `ArticleIntrouvableException` partout.

---

## 3. Main (`src/main/kotlin/ex4_stock/Main.kt`, à créer)

1. Créer un `InMemoryArticleRepository` et un `StockService(repository)`.
2. Brancher un listener qui affiche `⚠ ALERTE : <nom> sous le seuil (<quantité>/<seuil>)`.
3. Créer 4 articles avec des seuils différents.
4. Faire des entrées pour chacun.
5. Faire des sorties dont une qui déclenche une alerte, et une qui échoue (stock insuffisant).
6. Afficher la liste des articles à réapprovisionner.
7. Afficher les mouvements d'un article.

---

## 4. Tests unitaires (`src/test/kotlin/ex4_stock/`)

Fichiers : `InMemoryArticleRepositoryTest.kt`, `StockServiceTest.kt`. Au moins **12 tests** :

**Repository**
1. `save` puis `findByReference` renvoie l'article
2. `findByReference` inconnu → `null`
3. `save` d'un article existant le remplace
4. `delete` le supprime

**StockService** (utilise `InMemoryArticleRepository` ou un faux repository écrit dans le test)
5. créer un article → quantité 0
6. créer deux fois la même référence → `IllegalArgumentException`
7. entrée de 10 → quantité 10
8. sortie supérieure au stock → `StockInsuffisantException` et le stock ne change pas
9. sortie qui passe sous le seuil → le listener est appelé (utilise un faux listener qui compte les appels)
10. sortie qui reste au-dessus du seuil → le listener n'est **pas** appelé
11. `aReapprovisionner` renvoie les bons articles dans le bon ordre
12. chaque entrée/sortie ajoute un mouvement
13. opération sur une référence inconnue → `ArticleIntrouvableException`

**Exemple de faux listener dans un test :**
```kotlin
class FakeListener : AlerteListener {
    val alertes = mutableListOf<Article>()
    override fun onSeuilAtteint(article: Article) { alertes += article }
}
```

---

## Auto-évaluation

- [ ] Mes diagrammes de classes et de séquence correspondent à mon code

- [ ] `StockService` ne contient aucune référence à `InMemoryArticleRepository`
- [ ] Je pourrais écrire `FichierArticleRepository` sans toucher à `StockService`
- [ ] Les tests du service n'ont pas besoin du `main`
