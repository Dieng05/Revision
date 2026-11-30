# Exercice 04 — Plateforme de paiement multi-prestataires (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

Le site e-commerce **KoraShop** vend en France et en Afrique de l'Ouest. Il accepte trois moyens de paiement, fournis par trois prestataires dont les **bibliothèques ne peuvent pas être modifiées** (package `externe`) :

| Prestataire | Classe | Particularités |
|---|---|---|
| Carte bancaire | `CardPayClient` | montants en **centimes** (`Long`), devise ISO, réponse sous forme de `Map` |
| Ancienne banque | `LegacyBankGateway` | tout passe en **XML**, montant avec **virgule**, codes `"00"`/`"12"`/`"99"` |
| Mobile money | `MobileMoneyApi` | montants **entiers en FCFA**, codes retour **négatifs** en cas d'erreur |

Dans le **domaine** de KoraShop, un montant est un `BigDecimal` en EUR, et un paiement renvoie un `ResultatPaiement`.

Le code de départ (`ServiceCommande.kt`) contient des `when (client.moyen)` répétés dans `payer` et `rembourser`, avec les conversions mélangées à la logique métier. Le module `ServiceAbonnement` a **recopié** la conversion pour la carte… avec un **bug d'arrondi** qui fait perdre un centime.

## Nouvelles exigences

1. Un 4ᵉ prestataire arrive : **CryptoPay**. Il travaille en **satoshis** et signale ses erreurs par des exceptions. Écrivez vous-même sa classe externe simulée, puis considérez-la comme non modifiable.
2. Le code métier (`ServiceCommande`, `ServiceAbonnement`) ne doit **plus jamais** importer une classe du package `externe`.
3. Il ne doit rester **aucun** `when` sur le moyen de paiement dans le code métier. Le choix du bon objet se fait **à un seul endroit**.
4. Chaque conversion (centimes, virgule et XML, FCFA, satoshis) doit être **écrite une seule fois** et testable **sans** le reste de l'application.
5. Les codes d'erreur propres à chaque prestataire sont traduits en **messages du domaine**.

## Pièges (lisez bien)

- Il y a trois sous-systèmes. Mais on ne cherche **pas** à offrir une interface simplifiée **devant un ensemble** de classes qui travaillent ensemble : chaque prestataire est **indépendant** et a sa propre interface, incompatible avec les autres.
- On ne cherche **pas** à contrôler l'accès à un objet (cache, sécurité, chargement différé).
- On ne sépare **pas** une abstraction de son implémentation pour les faire évoluer chacune dans une hiérarchie indépendante. Les interfaces externes existent **déjà** et sont imposées.
- Un patron complémentaire, souvent de **création**, peut servir pour l'exigence 3. Il ne compte pas comme réponse principale.

## Travail demandé

1. **Analyse** : listez les limites du code de départ. Expliquez la cause du bug d'arrondi et pourquoi la duplication l'a rendu possible.
2. **Identification**
   - Quel patron GoF est le patron **principal** ? Citez la phrase décisive.
   - Écartez au moins **deux** autres patrons, avec 2 lignes chacun.
   - Votre patron existe en deux variantes : *de classe* et *d'objet*. Laquelle choisissez-vous en Kotlin, et pourquoi ? Pensez à l'héritage, aux classes `final` et à la composition.
3. **Conception**
   - **Diagramme de classes complet** : l'interface cible du domaine, les classes qui font la traduction, les classes externes (marquées `<<externe>>`), le client et le point de choix unique.
   - **Diagramme de séquence** : un client paie 10 € par mobile money. Montrez la conversion en FCFA, l'appel à l'API externe et la traduction du code retour en `ResultatPaiement`.
4. **Implémentation en Kotlin**
   - Toutes les opérations renvoient des valeurs.
   - Corrigez le bug d'arrondi : 19,99 € doit donner **1999** centimes.
5. **Extension** : ajoutez CryptoPay (1 BTC = 100 000 000 satoshis, taux EUR→BTC passé en paramètre) **sans modifier** `ServiceCommande` ni les traductions existantes.
6. **Synthèse** : participants du patron et leur correspondance dans votre solution. En quoi votre patron respecte-t-il les principes de responsabilité unique (SRP) et ouvert/fermé (OCP) ?

## Tests à écrire

- Adaptez les tests fournis. Le test `BUG ACTUEL` doit être **corrigé** (1999 centimes).
- Testez **chaque** classe de traduction de façon **isolée**, en lui passant une fausse classe externe ou la classe simulée.
- Testez la traduction de **chaque** code d'erreur : `"12"`, `"99"`, `-1`, `-2`, et l'exception CryptoPay.
- Testez le remboursement pour chaque moyen de paiement.
- Testez les arrondis : 0,005 € en centimes, 0,01 € en FCFA. Expliquez le résultat attendu.
- Un moyen de paiement inconnu lève une exception **au point de choix unique**.
- **Extension** : un paiement CryptoPay fonctionne sans modification de `ServiceCommande`.

## Lancer le projet

```bash
mvn test
```

## Barème indicatif (sur 20)

| Partie | Points |
|---|---|
| Analyse + identification + justification | 4 |
| Diagramme de classes | 4 |
| Diagramme de séquence | 2 |
| Code Kotlin | 6 |
| Tests | 4 |
