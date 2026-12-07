# Entraînement — Conception, Kotlin et tests

Des exercices **un par un**, sans patron imposé. On travaille :

- la **conception** : interfaces, composition plutôt qu'héritage, typage (`Document` / `Empruntable`), `data class`, `enum`, `sealed`… ;
- le **Kotlin** : `init` + `require` / `check`, `?:`, `as?`, valeurs par défaut, boucles fonctionnelles (`filter`, `map`, `any`, `all`, `none`, `firstOrNull`, `sumOf`, `sortedBy`…), fonctions qui renvoient un `Boolean` ;
- les **tests** : `assertEquals` (avec tolérance pour les `Double`), `assertTrue` / `assertFalse`, `assertFailsWith`, `@BeforeTest`.

Références : `patron de création/cours/kotlin (1).pdf`, `boucles_fonctionnelles.pdf`, `Fiche_Assertions_Tests_Kotlin.pdf`.

| N° | Sujet | Notions principales |
|---|---|---|
| 01 | Médiathèque (★★) | interfaces, composition, `require`/`check`, `as?`, booléens, `filter`/`none`/`all` |
| 02 | Épicerie en ligne (★★★★, sans squelette) | `value class`, opérateurs, panier immuable, promotions composables, `fun interface`, `sealed` + `Resultat<out T>` générique, délégation `by`, machine à états, `groupBy`/`fold` |

Chaque exercice est un projet Maven indépendant :

```bash
cd exercice_01
mvn test
```

Dans IntelliJ : clic droit sur `pom.xml` → *Add as Maven Project*, puis ▶ à côté de la classe de test ou de `main`.
