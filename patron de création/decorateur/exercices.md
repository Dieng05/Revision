# Decorator — Structure

## Rappel du patron
- **Intention** : ajouter **dynamiquement** des responsabilités supplémentaires à un objet, sans modifier sa classe. Les décorateurs offrent une alternative souple à l'héritage pour étendre des fonctionnalités.
- **Problème résolu** : sans ce patron, chaque combinaison de fonctionnalités demanderait sa propre sous-classe (explosion du nombre de classes : `CafeLait`, `CafeLaitSucre`, `CafeLaitSucreChantilly`…), et il serait impossible d'ajouter ou de retirer une fonctionnalité pendant l'exécution.
- **Participants** :
    - **Component** : l'interface commune à l'objet de base et aux décorateurs.
    - **ConcreteComponent** : l'objet de base, auquel on ajoute des responsabilités.
    - **Decorator** : la classe abstraite qui implémente Component et contient une référence vers un Component qu'elle enveloppe.
    - **ConcreteDecorator** : un décorateur qui ajoute une responsabilité précise avant et/ou après avoir délégué l'appel à l'objet enveloppé.
- **Quand l'utiliser** :
    - Quand on veut ajouter des fonctionnalités à un objet sans modifier sa classe.
    - Quand les fonctionnalités peuvent être combinées librement entre elles.
    - Quand l'héritage produirait un nombre de sous-classes trop important.

## Exercice 1 — Boissons d'un café (facile)

**Contexte** : un café propose des boissons de base (expresso, thé, chocolat chaud) auxquelles le client peut ajouter des suppléments : lait, sucre, chantilly, sirop de caramel. Chaque supplément modifie le prix et la description de la boisson. Créer une classe pour chaque combinaison serait impossible à maintenir. Le patron **Decorator** permet d'ajouter les suppléments un par un.

Vous devez modéliser le système de commande de boissons.

Le système contient :
- Une interface **Boisson** avec `description()` et `prix()` (**obligatoire**).
- Trois boissons de base : **Expresso** (2,00 €), **The** (1,80 €), **ChocolatChaud** (2,50 €) (**obligatoires**).
- Quatre suppléments : **Lait** (+0,30 €), **Sucre** (+0,10 €), **Chantilly** (+0,50 €), **Caramel** (+0,60 €) (**optionnels**, combinables librement).
- **Contrainte** : un même supplément peut être ajouté plusieurs fois (par exemple double sucre).
- **Contrainte** : la description doit lister tous les suppléments dans l'ordre d'ajout (par exemple « Expresso, Lait, Sucre »).

**Travail demandé :**
1. Réalisez le diagramme UML du patron Decorator.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Vérifiez le prix et la description d'un expresso simple.
    - Vérifiez un expresso avec lait et sucre.
    - Vérifiez un chocolat chaud avec chantilly, caramel et lait.
    - Vérifiez un thé avec double sucre (le supplément est compté deux fois).
    - Vérifiez que l'ordre d'ajout des suppléments est respecté dans la description, mais ne change pas le prix.

## Exercice 2 — Traitement de flux de texte (moyen)

**Contexte** : une application de messagerie doit envoyer des messages en appliquant plusieurs traitements : passage en majuscules, suppression des espaces en trop, compression, chiffrement, encodage en Base64. Selon le contexte, on n'applique pas les mêmes traitements, et l'**ordre** des traitements a une importance. Le patron **Decorator** permet d'empiler les traitements à la demande.

Vous devez modéliser un système de traitement de messages.

Le système contient :
- Une interface **FluxTexte** avec `ecrire(texte: String): String` qui renvoie le texte transformé, et `lire(texte: String): String` qui applique la transformation inverse (**obligatoire**).
- Un flux de base **FluxSimple** qui renvoie le texte sans modification (**obligatoire**).
- Les décorateurs suivants (**optionnels**, combinables) :
    - **Nettoyage** : supprime les espaces au début, à la fin et les espaces multiples (pas d'inverse : `lire` renvoie le texte tel quel).
    - **Chiffrement** : applique un chiffrement de César avec un décalage donné (inverse : décalage opposé).
    - **Base64** : encode en Base64 (inverse : décode).
    - **Majuscules** : met le texte en majuscules (pas d'inverse).
- **Contrainte** : `lire(ecrire(texte))` doit redonner le texte d'origine lorsque seuls des décorateurs réversibles (Chiffrement, Base64) sont utilisés. Pour cela, `lire` doit appliquer les traitements **dans l'ordre inverse** de `ecrire` : expliquez pourquoi.
- **Contrainte** : le décalage du chiffrement doit être compris entre 1 et 25.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Decorator.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Vérifiez chaque décorateur seul avec un texte connu (par exemple César de décalage 3 : `"abc"` → `"def"`).
    - Combinez Nettoyage puis Majuscules et vérifiez le résultat sur `"  bonjour    le   monde  "`.
    - Combinez Chiffrement puis Base64, écrivez un message, relisez-le et vérifiez que vous retrouvez le message d'origine.
    - Inversez l'ordre (Base64 puis Chiffrement) et vérifiez que le texte écrit est différent, mais que la relecture fonctionne toujours.
    - Cas limite : un texte vide doit traverser toute la chaîne de décorateurs sans erreur.
    - Cas limite : un décalage de 0 ou de 26 doit être refusé.

## Exercice 3 — Pipeline de traitement de requêtes HTTP (difficile)

**Contexte** : le serveur d'une application de covoiturage reçoit des requêtes HTTP. Avant d'atteindre le traitement métier, chaque requête peut passer par plusieurs couches : **journalisation**, **authentification**, **limitation du nombre d'appels**, **mise en cache**. Ces couches doivent pouvoir être activées, désactivées et réordonnées selon la route appelée, sans modifier le traitement métier. Le patron **Decorator** permet de construire ce pipeline.

Vous devez modéliser un pipeline de traitement de requêtes.

Le système contient :
- Une classe **Requete** avec une méthode HTTP (`GET`, `POST`…), un chemin, des en-têtes (dont un éventuel jeton d'authentification) et l'adresse IP du client (**obligatoire**).
- Une classe **Reponse** avec un code de statut (200, 401, 429…) et un corps (**obligatoire**).
- Une interface **Gestionnaire** avec `traiter(requete: Requete): Reponse` (**obligatoire**).
- Un gestionnaire de base **GestionnaireTrajets** qui renvoie la liste des trajets disponibles (contenu simulé) (**obligatoire**).
- Les décorateurs suivants (**optionnels**, combinables) :
    - **Journalisation** : enregistre la méthode, le chemin, le code de statut et la durée de traitement de chaque requête.
    - **Authentification** : vérifie la présence d'un jeton valide ; sinon, renvoie une réponse **401** sans appeler la suite du pipeline.
    - **LimitationDebit** : autorise au maximum *n* requêtes par adresse IP ; au-delà, renvoie une réponse **429** sans appeler la suite.
    - **Cache** : pour les requêtes `GET` uniquement, renvoie la réponse déjà calculée pour le même chemin sans appeler la suite ; les requêtes `POST` ne sont jamais mises en cache.
- **Contrainte d'ordre** : expliquez par écrit ce qui change si l'on place le Cache **avant** ou **après** l'Authentification, et quel ordre est sûr. Faites de même pour la Journalisation (doit-elle enregistrer les requêtes refusées ?).
- **Contrainte de combinaison** : écrivez un **Builder** de pipeline qui permet d'activer les couches avec une API fluide (`avecJournalisation()`, `avecAuthentification()`, …) et qui les assemble toujours dans l'ordre sûr que vous avez justifié, quel que soit l'ordre des appels.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Decorator, en faisant apparaître le Builder de pipeline.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Envoyez une requête valide à travers un pipeline complet et vérifiez la réponse 200.
    - Envoyez une requête sans jeton et vérifiez la réponse 401, et que le gestionnaire de base n'a **pas** été appelé.
    - Avec une limite de 3 requêtes, envoyez 4 requêtes depuis la même IP et vérifiez que la quatrième reçoit 429 ; vérifiez qu'une autre IP n'est pas bloquée.
    - Envoyez deux fois le même `GET` et vérifiez que le gestionnaire de base n'a été appelé qu'une fois ; envoyez deux `POST` et vérifiez qu'il a été appelé deux fois.
    - Vérifiez que la journalisation enregistre aussi les requêtes refusées (401 et 429), avec leur code.
    - Vérifiez qu'un utilisateur non authentifié ne peut **jamais** obtenir une réponse du cache.
    - Construisez le pipeline avec le Builder en appelant les méthodes dans un ordre quelconque, et vérifiez que l'ordre final des couches est l'ordre sûr.