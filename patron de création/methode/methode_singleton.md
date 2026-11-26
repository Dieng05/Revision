# Méthode Singleton — les étapes à suivre à l'examen

Phrase à retenir : **« Un constructeur fermé, une instance cachée, une porte d'entrée. »**

---

## PARTIE A — Lire l'énoncé (avant de toucher quoi que ce soit)

**Étape A1.** Repérer **la classe qui doit être unique**. C'est le nom qui revient avec « unique », « un seul », « partagé par toute l'application ».

**Étape A2.** Faire 3 listes au brouillon :
- **Attributs** → noter à côté : *obligatoire*, *optionnel*, *valeur par défaut*, *règle* (ex. « strictement positif »).
- **Opérations** → chaque verbe de l'énoncé (ajouter, afficher, compter, lire, modifier, réinitialiser…).
- **Contraintes** → chercher les mots-clés :
  - « impossible de créer depuis l'extérieur » → constructeur privé
  - « au premier accès » → initialisation paresseuse
  - « plusieurs threads » → thread-safe (synchronisé + double vérification)
  - « refusée », « invalide » → exception

**Étape A3.** Repérer les **classes annexes** : un mot avec des valeurs fixes (INFO / ERREUR…) → `enum` ; un petit objet qui regroupe des données (un message, une connexion) → classe de données.

---

## PARTIE B — Diagramme de classe

**Étape B1.** Dessiner d'abord **la classe Singleton seule**, avec le stéréotype `<<Singleton>>`.

**Étape B2.** Y mettre **les 3 éléments du patron**, toujours dans cet ordre :
1. un attribut **privé et statique** `instance` du type de la classe elle-même ;
2. un **constructeur privé** (`-`) ;
3. une méthode **publique et statique** `getInstance()` qui renvoie le type de la classe.

**Étape B3.** Ajouter les **attributs métier** de la liste A2, tous privés (`-`), avec leur type.

**Étape B4.** Ajouter les **opérations métier** de la liste A2, publiques (`+`), avec paramètres et type de retour. Ajouter une opération `reinitialiser()` / `vider()` : elle servira aux tests.

**Étape B5.** Dessiner les **classes annexes** (enum, classe de données).

**Étape B6.** Tracer les **relations** :
- `Client --> Singleton` (le client utilise le singleton) ;
- `Singleton --> Singleton : instance` (l'auto-association, c'est la signature du patron) ;
- composition vers la classe annexe si le singleton la contient (avec la multiplicité, ex. `0..*`).

**Étape B7.** Ajouter une **note** sur `getInstance()` : « si instance est nulle, on la crée ; on renvoie instance ».

---

## PARTIE C — Diagramme de séquence

Le scénario est **toujours le même**, on change juste les noms.

**Étape C1.** Placer les lignes de vie : **deux clients** (deux modules différents), la **classe** Singleton (pour l'appel statique), puis **l'objet** instance.

**Étape C2.** Client 1 appelle `getInstance()`.

**Étape C3.** Cadre `alt` « instance == null » : la classe **crée** l'objet, puis le mémorise dans `instance`.

**Étape C4.** L'instance est renvoyée au client 1, qui fait **un appel métier** (ex. ajouter).

**Étape C5.** Client 2 appelle `getInstance()` → une note « déjà créée, pas de création » → il reçoit **la même instance**.

**Étape C6.** Client 2 fait un appel métier qui **montre l'effet** de ce qu'a fait le client 1 (ex. compter → 1).

**Étape C7 (si exception dans l'énoncé).** Un appel avec une valeur invalide → retour en pointillé « exception, ancienne valeur conservée ».

**Étape C8 (si thread-safe).** Remplacer les deux clients par deux threads en parallèle (`par`), montrer le bloc synchronisé et le **second test** « instance == null » qui empêche le second thread de recréer.

---

## PARTIE D — Développement (dans cet ordre, compiler après chaque étape)

**Étape D1.** Écrire les **classes annexes** d'abord (enum, classe de données) : elles ne dépendent de rien.

**Étape D2.** La classe Singleton est une **`class` normale** (pas un `object`) avec un **constructeur privé**.

**Étape D3.** Dans son **`companion object`** (= la partie statique) :
- l'attribut `instance` **privé**, **nullable**, initialisé à **null** ;
- la fonction `getInstance()` : *si instance est nulle → la créer ; renvoyer instance*.
- thread-safe : marquer `instance` `@Volatile`, et dans `getInstance()` faire : test → bloc `synchronized` → **re-test** → création.

**Étape D4.** Les **attributs métier** : tous `private`.
- obligatoire avec valeur par défaut → initialisé directement avec cette valeur ;
- liste → liste mutable privée, et on renvoie une **copie** vers l'extérieur ;
- compteur en lecture seule → setter privé.

**Étape D5.** Les **opérations métier**, une par une. Pour chaque règle de validation : **vérifier d'abord, modifier ensuite** (avec `require`). Comme ça, si c'est refusé, l'ancienne valeur reste.

**Étape D6.** L'opération `reinitialiser()` / `vider()`.

**Étape D7.** Un petit `main` avec deux « modules » qui récupèrent l'instance → afficher `===`.

---

## PARTIE E — Tests unitaires

**Étape E1.** Créer la classe de test. **Premier réflexe** : un `@BeforeEach` qui appelle `reinitialiser()` sur l'instance.
*Pourquoi ?* L'instance unique survit d'un test à l'autre : sans ça, les tests passent un par un mais échouent ensemble.

**Étape E2.** Recopier **chaque ligne « Tests : » de l'énoncé** en nom de test (entre backticks). Ça fait le plan.

**Étape E3.** Remplir dans cet ordre (toujours les mêmes) :
1. **Unicité** : deux `getInstance()` → `assertSame` (comparaison par **référence**, pas `assertEquals`).
2. **État partagé** : modifier via la référence 1, vérifier via la référence 2.
3. **Valeurs par défaut**.
4. **Fonctionnalités métier** (ordre, comptage…).
5. **Cas limites** : vide, valeur invalide → `assertThrows` **puis** vérifier que l'ancienne valeur est conservée.
6. **Bonus** : constructeur privé (par réflexion).
7. **Thread-safe** : lancer 10+ threads qui démarrent en même temps, ranger les instances obtenues dans un ensemble concurrent → l'ensemble doit avoir une taille de **1**.

---

## EXEMPLE COMPLET : appliquer la méthode à l'exercice 1 (Journal)

**A1.** Classe unique → **Journal** (« un journal unique », « tous les modules écrivent dans le même journal »).

**A2.**
- Attributs : liste de messages (obligatoire, ordre d'arrivée).
- Opérations : ajouter(niveau, texte), afficher(), compter(niveau).
- Contraintes : « impossible de créer un second journal depuis l'extérieur » → constructeur privé. Pas de « premier accès » ni de threads → forme classique simple.

**A3.** Annexes : **Niveau** (INFO, AVERTISSEMENT, ERREUR) → enum ; **Message** (niveau + texte) → classe de données.

**B1-B2.** Journal `<<Singleton>>` : `- instance : Journal` (statique), `- Journal()`, `+ getInstance() : Journal` (statique).

**B3.** `- messages : liste de Message`.

**B4.** `+ ajouter(niveau, texte)`, `+ afficher() : String`, `+ compter(niveau) : Int`, `+ vider()`.

**B5.** Enum Niveau, classe Message (niveau, texte).

**B6.** Client → Journal ; Journal → Journal « instance » ; Journal ◆— 0..* Message ; Message → Niveau.

**B7.** Note sur getInstance.

**C1-C6.** moduleConnexion appelle getInstance → création (alt) → ajouter(INFO, « Connexion de alice ») → moduleEmprunt appelle getInstance → même instance → compter(INFO) renvoie **1**.

**D1.** Niveau, puis Message.
**D2.** Journal : classe avec constructeur privé.
**D3.** Companion : instance nulle au départ, getInstance avec le « si nulle → créer ».
**D4.** Liste mutable privée de messages ; getMessages renvoie une copie.
**D5.** ajouter (refuser un texte vide), afficher (« Journal vide » si vide), compter (filtrer par niveau).
**D6.** vider.
**D7.** main : trois modules écrivent, on affiche depuis une autre référence.

**E1.** `@BeforeEach` → vider le journal.
**E2-E3.**
1. deux récupérations → même instance ;
2. ajout via la réf 1 → visible via la réf 2 ;
3. (pas de valeur par défaut ici) ;
4. ordre d'ajout respecté ; comptage par niveau ;
5. journal vide → compter = 0 partout, afficher = « Journal vide » ; texte vide refusé ;
6. constructeur privé.

---

## Pièges à éviter
- Utiliser `object` alors que l'énoncé attend la forme classique → le **citer** en justification, mais coder la forme `getInstance()`.
- Oublier le reset dans `@BeforeEach`.
- `assertEquals` au lieu de `assertSame` pour tester l'unicité.
- Modifier la valeur **avant** de la valider → l'ancienne valeur est perdue.
- Thread-safe sans `@Volatile` ou sans le second test dans le bloc synchronisé.
- Classe de données pour un objet qu'on doit comparer par identité (ex. une connexion) → l'égalité devient trompeuse.
