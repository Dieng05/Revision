# Exercice 08 — Tarification d'une application de VTC (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

L'application **TeranGo** (VTC à Dakar et à Paris) propose plusieurs **façons de calculer le prix** d'une même course :

| Mode | Règle |
|---|---|
| Standard | 2 € + 1,10 €/km + 0,25 €/min |
| Pointe | standard × 1,5 |
| Partagé | standard × 0,7 |
| Aéroport | forfait de 35 € si la course va à l'aéroport, sinon standard |
| Abonné | standard × 0,85, avec un minimum de 5 € |

Avant de commander, l'usager voit un **comparateur** qui affiche le prix de chaque mode, puis il **choisit** celui qu'il veut. Le service marketing veut aussi pouvoir **imposer** un mode depuis le back-office (par exemple « Pointe » les soirs de match).

Le code de départ (`Tarification.kt`) contient un `when (mode)` sur des chaînes de caractères. Le `ServiceFacturation` a **recopié** ce calcul pour ajouter le pourboire, et a mal recopié le coefficient de pointe : la facture ne correspond pas au prix annoncé.

## Nouvelles exigences

1. Nouveau mode **« Nuit »** (22 h – 6 h) : standard × 1,25.
2. Nouveau mode **« Tabaski »** : −20 % sur le standard, actif seulement certains jours. Le marketing veut l'**activer et le désactiver pendant l'exécution**, sans redéployer.
3. Ajouter un mode ne doit **modifier** ni `CalculateurPrix`, ni `ServiceFacturation`.
4. Le calcul d'un mode doit être **écrit une seule fois** et testable **seul**.
5. Le prix facturé doit **toujours** être celui du mode choisi au moment de la commande, même si le marketing change le mode actif entre-temps.
6. Les modes disponibles dépendent de la ville : pas de « Tabaski » à Paris, pas de « Partagé » à Dakar.

## Pièges (lisez bien)

- La course passe par plusieurs étapes (commandée, en cours, terminée). Mais le prix ne dépend **pas** de l'étape de la course : il dépend d'un **choix fait de l'extérieur**.
- Tous les modes partent du prix standard. Faut-il pour autant une classe mère avec un algorithme figé et des sous-classes qui redéfinissent une étape ? Comparez avec une solution par **composition**, en pensant à l'exigence 2.
- Un mode « −20 % » qui s'appliquerait **par-dessus** n'importe quel autre mode relèverait d'un autre patron. Ici, on demande de **choisir un seul** mode : restez dans ce cadre, mais signalez la différence dans votre synthèse.
- En Kotlin, une simple fonction `(Course) -> Double` peut jouer le rôle d'une classe. Est-ce encore le même patron ?

## Travail demandé

1. **Analyse** : listez au moins **cinq** limites du code de départ (chaînes magiques, duplication, ouvert/fermé, cohérence annonce/facture, testabilité…).
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Écartez **deux** autres patrons, dont celui du premier piège. Au moins 3 lignes par patron écarté.
   - Nommez les participants et associez-les à vos classes.
3. **Conception**
   - **Diagramme de classes** complet, avec le registre des modes par ville.
   - **Diagramme de séquence** : l'usager ouvre le comparateur, choisit « Pointe », la course se termine, la facture est émise avec un pourboire de 2 €.
4. **Implémentation en Kotlin**
   - Plus aucune chaîne magique ni `when` sur le mode dans le code métier.
   - Proposez **deux** versions : une avec interface + classes, une avec des lambdas. Laquelle gardez-vous ?
5. **Extension** : ajoutez « Nuit » et « Tabaski » sans modifier les fichiers existants.
6. **Synthèse** : en 5 lignes, différence d'**intention** entre votre patron et le patron *État* (exercice 07). Leurs diagrammes sont presque identiques.

## Tests à écrire

- Adaptez les tests fournis : les valeurs attendues ne changent pas. Le test `BUG ACTUEL` doit être **corrigé**.
- Un test par mode, **sans** instancier `CalculateurPrix`.
- Le comparateur de Dakar ne propose pas « Partagé » ; celui de Paris ne propose pas « Tabaski ».
- Le marketing change le mode actif **après** la commande : la facture garde le mode d'origine.
- Activer puis désactiver « Tabaski » pendant l'exécution.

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
