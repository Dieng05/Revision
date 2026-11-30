# Exercice 12 — Documents commerciaux multi-pays (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

Le grossiste **AfriDistrib** a des filiales en France et au Sénégal. Pour chaque vente, il produit **trois documents** : une facture, un bon de livraison et, si besoin, une relance. Ces documents **dépendent du pays** :

| | France | Sénégal |
|---|---|---|
| Identifiant légal | SIRET | NINEA |
| Devise | EUR | FCFA (1 € = 655,957 FCFA) |
| TVA | 20 % | 18 % |
| Transporteur | Colissimo | DakarExpress |
| Relance | J+30 | J+45 |

Les trois documents d'un même dossier doivent **toujours** venir du **même pays**.

Le code de départ (`Documents.kt`) contient trois générateurs, chacun avec son propre `when (pays)`. La relance sénégalaise a été copiée depuis la France et applique **20 %** de TVA. Le `ServiceVente` reçoit **un pays par document** : rien n'empêche d'envoyer une facture en FCFA avec une relance en euros, ce qui est arrivé à un client.

## Nouvelles exigences

1. Ouverture d'une filiale en **Côte d'Ivoire** : identifiant NCC, FCFA, TVA 18 %, transporteur AbidjanLog, relance à J+60. Elle s'ajoute en **écrivant de nouvelles classes**, sans modifier les générateurs existants ni `ServiceVente`.
2. Le pays est choisi **une seule fois**, au démarrage de l'application, à partir de la configuration de la filiale.
3. Il doit être **impossible**, par construction, de produire un dossier qui mélange deux pays.
4. `ServiceVente` ne doit connaître **aucune** classe propre à un pays.
5. Un 4ᵉ document, l'**avoir**, sera ajouté l'an prochain. Évaluez ce que cela coûtera dans votre solution.

## Pièges (lisez bien)

- Il existe un patron plus simple qui délègue la création d'**un seul** produit à une sous-classe. Ici, on crée **plusieurs produits apparentés** qui doivent rester cohérents entre eux.
- La différence entre les pays n'est pas seulement un taux de TVA : identifiant, devise, transporteur et délai changent **ensemble**. Une simple injection de taux ne suffit pas.
- Faut-il que la fabrique du pays soit un *singleton* ? C'est une question **secondaire**, qui ne doit pas guider votre choix principal. Discutez-la en Kotlin (`object`).

## Travail demandé

1. **Analyse** : listez au moins **cinq** limites du code de départ.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Écartez **deux** autres patrons, dont celui du premier piège. Au moins 3 lignes chacun.
   - Nommez les participants (fabrique abstraite, fabriques concrètes, produits abstraits, produits concrets, client) et associez-les à vos classes.
3. **Conception**
   - **Diagramme de classes** complet pour la France, le Sénégal **et** la Côte d'Ivoire.
   - **Diagramme de séquence** : démarrage avec la configuration « SN », puis création d'un dossier complet.
4. **Implémentation en Kotlin**
   - Plus aucun `when (pays)` dans le code métier. Le seul `when` autorisé lit la configuration au démarrage.
   - La conversion EUR → FCFA et le calcul de TVA ne sont écrits **qu'une fois**.
5. **Extension** : ajoutez la Côte d'Ivoire. Listez les fichiers créés et vérifiez qu'**aucun** fichier existant n'a été modifié.
6. **Synthèse** : en 5 lignes, expliquez pourquoi ajouter un **nouveau pays** est facile mais ajouter un **nouveau document** (l'avoir) est coûteux avec ce patron.

## Tests à écrire

- Adaptez les tests fournis. Les tests `BUG ACTUEL` et `DEFAUT ACTUEL` doivent être **inversés** (le mélange ne doit même plus compiler).
- Pour chaque pays, les trois documents d'un dossier utilisent la même devise et le même taux.
- La facture et la relance d'un même dossier affichent le **même** montant TTC.
- Côte d'Ivoire : un dossier complet, écrit sans modifier les fichiers existants.
- Configuration inconnue (« ML ») → exception explicite au démarrage.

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
