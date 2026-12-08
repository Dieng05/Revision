# Exercices Kotlin – Conception, implémentation, main, tests

6 exercices progressifs. Chaque énoncé (fichier `ENONCE.md` dans chaque package) est découpé en 4 parties :

1. **Conception** – les diagrammes de classes et de séquence à faire AVANT de coder
2. **Implémentation** – les fichiers à créer dans `src/main/kotlin/<package>/`
3. **Main** – le scénario à dérouler dans `src/main/kotlin/<package>/Main.kt`
4. **Tests unitaires** – les cas de test à écrire dans `src/test/kotlin/<package>/`

## Structure

```
entrainement-kotlin/
├── src/main/kotlin/<package>/   ENONCE.md  (tu crées tes classes et ton Main.kt ici)
└── src/test/kotlin/<package>/   (tu crées tes tests ici)
```

Packages : `ex1_bibliotheque`, `ex2_banque`, `ex3_panier`, `ex4_stock`, `ex5_reservation`, `ex6_livraison`.

Diagrammes : à faire toi-même (PlantUML, outil UML ou papier). Plugin conseillé dans IntelliJ : **PlantUML Integration**.

## Installation

- Ouvrir le dossier dans **IntelliJ IDEA** (File > Open > choisir le dossier `entrainement-kotlin`).
- Projet **Maven + Kotlin + Spring Boot** : IntelliJ détecte le `pom.xml` et télécharge les dépendances (JDK 17 requis).
- Crée ton `Main.kt` dans le package, puis flèche verte à côté de `fun main()`.
- Lancer les tests : flèche verte à côté de la classe de test, ou dans un terminal :

```bash
mvn test                               # tous les tests
mvn test -Dtest="ex1_bibliotheque.**"   # seulement l'exercice 1
```

(ou via l'onglet **Maven** d'IntelliJ > Lifecycle > test)

## Méthode à suivre pour CHAQUE exercice

| Étape | Durée conseillée | Livrable |
|---|---|---|
| 1. Lire l'énoncé, souligner noms (classes) et verbes (méthodes) | 5 min | – |
| 2. Diagrammes de classes + de séquence | 15–20 min | diagrammes |
| 3. Coder le modèle (`data class`, `enum`, `interface`) | – | fichiers du modèle |
| 4. Coder la logique métier (services) | – | fichiers des services |
| 5. Écrire les tests au fur et à mesure | – | tests verts |
| 6. Dérouler le scénario du `main` | – | sortie console |
| 7. Auto-évaluation (grille en fin d'énoncé) | 5 min | – |

## Rappel : kotlin.test

Annotations : `@Test`, `@BeforeTest`. Assertions utiles : `assertEquals(attendu, obtenu)`, `assertTrue`, `assertFalse`,
`assertNull`, `assertNotNull`, `assertFailsWith<TypeException> { ... }`, `assertContentEquals`.

## Correction

Quand un exercice est fini, envoie le code (package dans `src/main` et `src/test`) avec tes diagrammes
pour une correction de la conception et du code.
