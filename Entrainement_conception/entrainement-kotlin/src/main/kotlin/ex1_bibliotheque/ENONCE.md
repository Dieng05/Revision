# Exercice 1 – Bibliothèque

**Niveau** : facile – **Durée** : 1 h 30 (conception 15 min, code 45 min, tests 30 min)
**Notions** : `data class`, classe métier, collections (`filter`, `find`, `sortedBy`), nullables, exceptions simples.

## Contexte

Une petite bibliothèque veut gérer ses livres et leurs emprunts.
Un livre est identifié par son ISBN. Un livre ne peut être emprunté que s'il est disponible.

---

## 1. Conception

Livrables : un **diagramme de classes** et un **diagramme de séquence** (PlantUML, outil UML ou papier).

### Diagramme de classes à produire

Faire le diagramme de classes contenant au minimum :

- `Livre` : isbn, titre, auteur, annee, disponible
- `Bibliotheque` : contient les livres et offre les opérations
- `LivreIntrouvableException`, `LivreDejaEmprunteException`

Questions à se poser (répondre par écrit) :
1. `Livre` doit-il être une `data class` ? Le champ `disponible` doit-il être `val` ou `var` ?
2. Quelle collection pour stocker les livres : `List`, `MutableList` ou `MutableMap<String, Livre>` ? Pourquoi ?
3. La liste interne doit-elle être visible de l'extérieur ? Comment l'exposer en lecture seule ?

### Diagramme de séquence à produire
Scénario : **`Main` appelle `bibliotheque.emprunter(isbn)`**.
- Participants : `Main`, `Bibliotheque`, `Livre`
- Montrer la recherche du livre, puis un fragment **`alt`** avec les 3 cas : livre introuvable (exception), livre déjà emprunté (exception), emprunt réussi (changement de `disponible`).

---

## 2. Implémentation (`src/main/kotlin/ex1_bibliotheque/`)

Fichiers attendus : `Livre.kt`, `Bibliotheque.kt`, `Exceptions.kt`.

`Bibliotheque` doit proposer :

| Méthode | Comportement |
|---|---|
| `ajouter(livre: Livre)` | ajoute le livre ; si l'ISBN existe déjà → `IllegalArgumentException` |
| `trouver(isbn: String): Livre?` | renvoie le livre ou `null` |
| `livresDe(auteur: String): List<Livre>` | livres de l'auteur, **insensible à la casse** |
| `emprunter(isbn: String)` | introuvable → `LivreIntrouvableException` ; déjà emprunté → `LivreDejaEmprunteException` |
| `rendre(isbn: String)` | introuvable → `LivreIntrouvableException` ; rendre un livre déjà disponible → `IllegalStateException` |
| `disponibles(): List<Livre>` | livres disponibles triés par année croissante |
| `nombreEmpruntes(): Int` | nombre de livres actuellement empruntés |

**Contraintes** : aucun `!!` dans `src/main`, la collection interne est `private`.

---

## 3. Main (`src/main/kotlin/ex1_bibliotheque/Main.kt`, à créer)

Scénario à dérouler :
1. Créer une bibliothèque et ajouter 5 livres (au moins 2 du même auteur).
2. Afficher les livres disponibles.
3. Emprunter 2 livres, afficher le nombre de livres empruntés.
4. Tenter d'emprunter un livre déjà emprunté → attraper l'exception et afficher son message.
5. Tenter d'emprunter un ISBN inexistant → attraper l'exception et afficher son message.
6. Rendre un livre, réafficher les disponibles.
7. Afficher les livres d'un auteur en écrivant son nom en minuscules.

Exemple de sortie :
```
Disponibles : [1949 - 1984 (Orwell), 1965 - Dune (Herbert), ...]
Empruntés : 2
Erreur : le livre 222 est déjà emprunté
Erreur : aucun livre avec l'ISBN 999
```

---

## 4. Tests unitaires (`src/test/kotlin/ex1_bibliotheque/BibliothequeTest.kt`)

Au moins **10 tests** :

1. ajouter un livre → `trouver` le renvoie
2. ajouter deux livres avec le même ISBN → `IllegalArgumentException`
3. `trouver` un ISBN inconnu → `null`
4. emprunter un livre disponible → il devient indisponible
5. emprunter un livre déjà emprunté → `LivreDejaEmprunteException`
6. emprunter un ISBN inconnu → `LivreIntrouvableException`
7. rendre un livre emprunté → il redevient disponible
8. rendre un livre déjà disponible → `IllegalStateException`
9. `livresDe("HERBERT")` trouve les livres de « Herbert »
10. `disponibles()` est trié par année et exclut les livres empruntés
11. (bonus) `nombreEmpruntes()` après 2 emprunts et 1 retour = 1

---

## Auto-évaluation

- [ ] Mes diagrammes de classes et de séquence correspondent à mon code
- [ ] Aucun `!!` dans `src/main`
- [ ] La collection interne n'est pas modifiable de l'extérieur
- [ ] Tous les tests passent
- [ ] Les noms de tests décrivent le comportement (`` `emprunter un livre déjà emprunté lève une exception` ``)
