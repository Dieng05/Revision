# Builder — Création

## Rappel du patron
- **Intention** : séparer la construction d'un objet complexe de sa représentation, afin qu'un même processus de construction puisse produire des représentations différentes.
- **Problème résolu** : sans ce patron, un objet avec beaucoup d'attributs (dont plusieurs optionnels) demande un constructeur énorme ou une multitude de constructeurs. Le code devient illisible et il est facile d'inverser deux paramètres.
- **Participants** :
    - **Product** : l'objet complexe à construire.
    - **Builder** : l'interface qui déclare les étapes de construction.
    - **ConcreteBuilder** : l'implémentation qui réalise les étapes, assemble les parties et fournit le produit final.
    - **Director** : la classe qui enchaîne les étapes dans un ordre donné pour produire des configurations prédéfinies.
- **Quand l'utiliser** :
    - Quand un objet a de nombreux paramètres, dont beaucoup sont optionnels.
    - Quand la construction se fait en plusieurs étapes, dans un ordre précis.
    - Quand on veut produire plusieurs variantes d'un même objet avec le même processus.

## Exercice 1 — Commande de pizza (facile)

**Contexte** : une pizzeria en ligne permet à ses clients de composer leur pizza. Une pizza a une taille, une pâte, une sauce et un nombre variable de garnitures. Créer une pizza avec un constructeur à dix paramètres serait illisible. Le patron **Builder** permet de construire la pizza étape par étape.

Vous devez modéliser un système de création de pizzas.

Une pizza contient :
- Une taille : `PETITE`, `MOYENNE` ou `GRANDE` (**obligatoire**).
- Un type de pâte : `FINE` ou `EPAISSE` (**obligatoire**).
- Une sauce : `TOMATE` ou `CREME` (**obligatoire**).
- Une liste de garnitures (fromage, jambon, champignons, olives…) (**optionnelle**, peut être vide).

- Le prix de base dépend de la taille ; chaque garniture ajoute 1,50 €.
- **Contrainte** : il doit être impossible d'obtenir une pizza sans taille, pâte ou sauce.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Builder.
2. Implémentez le Builder en Kotlin.
3. Tests :
    - Construisez une pizza Margherita (moyenne, pâte fine, tomate, fromage) et vérifiez tous ses attributs.
    - Construisez une pizza grande avec quatre garnitures et vérifiez le prix calculé.
    - Construisez une pizza sans garniture et vérifiez que la liste est vide et que le prix est le prix de base.
    - Cas limite : tentez de construire une pizza sans sauce et vérifiez qu'une exception est levée.

## Exercice 2 — Réservation de voyage organisé (moyen)

**Contexte** : une agence de voyages vend des séjours composés de plusieurs prestations. Certains clients veulent seulement un vol et un hôtel, d'autres ajoutent une voiture de location, une assurance, des excursions. L'agence propose aussi des formules toutes prêtes (« Week-end », « Séjour famille », « Voyage de luxe »). Le patron **Builder**, avec un **Director**, permet de construire à la fois des voyages sur mesure et des formules standard.

Vous devez modéliser un système de construction de voyages.

Un voyage contient :
- Une destination (**obligatoire**).
- Une date de départ et une date de retour (**obligatoires**).
- Un nombre de voyageurs (**obligatoire**, au moins 1).
- Un vol aller-retour (**obligatoire**).
- Un hôtel avec un nombre d'étoiles (**optionnel**).
- Une voiture de location (**optionnelle**).
- Une assurance annulation (**optionnelle**).
- Une liste d'excursions (**optionnelle**).

- Une classe **Directeur** propose trois formules :
    - **Week-end** : vol + hôtel 3 étoiles, 2 nuits, sans option.
    - **Séjour famille** : vol + hôtel 3 étoiles + voiture + assurance, 4 voyageurs.
    - **Voyage de luxe** : vol + hôtel 5 étoiles + voiture + assurance + deux excursions.
- **Contrainte** : la date de retour doit être postérieure à la date de départ.
- **Contrainte** : un voyage doit pouvoir afficher un récapitulatif lisible de toutes ses prestations.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Builder, en faisant apparaître le Directeur.
2. Implémentez le Builder et le Directeur en Kotlin.
3. Tests :
    - Construisez chacune des trois formules avec le Directeur et vérifiez leurs prestations.
    - Construisez un voyage sur mesure (vol + voiture, sans hôtel) sans passer par le Directeur et vérifiez qu'il est valide.
    - Vérifiez que le récapitulatif n'affiche que les prestations présentes.
    - Cas limite : une date de retour antérieure à la date de départ doit lever une exception.
    - Cas limite : un nombre de voyageurs égal à 0 doit lever une exception.
    - Cas limite : un voyage sans destination doit être refusé.
    - Vérifiez que deux voyages construits avec le même builder réutilisé ne partagent pas leurs données (pas d'excursions qui « fuient » d'un voyage à l'autre).

## Exercice 3 — Générateur de requêtes SQL (difficile)

**Contexte** : une application de gestion de stock doit construire dynamiquement des requêtes SQL de type `SELECT` selon les filtres choisis par l'utilisateur dans l'interface. Écrire ces requêtes à la main par concaténation de chaînes provoque des erreurs (oubli du `WHERE`, `AND` en trop, ordre des clauses incorrect). Le patron **Builder** permet de construire des requêtes **valides** étape par étape, avec une API fluide.

Vous devez modéliser un constructeur de requêtes SQL.

Une requête contient :
- Le nom de la table (**obligatoire**).
- La liste des colonnes sélectionnées (**optionnelle** : si elle est vide, on sélectionne `*`).
- Une liste de conditions combinées par `AND` (**optionnelle**).
- Une clause de tri sur une colonne, ascendante ou descendante (**optionnelle**).
- Une limite du nombre de résultats (**optionnelle**, entier strictement positif).
- Un décalage (`OFFSET`) (**optionnel**, autorisé **uniquement** si une limite est définie).

- **Contrainte de validation** : la méthode finale de construction doit refuser une requête invalide :
    - table absente ou vide ;
    - limite nulle ou négative ;
    - décalage sans limite ;
    - tri sur une colonne qui n'est pas sélectionnée (lorsque des colonnes sont précisées).
- **Contrainte d'ordre** : quel que soit l'ordre des appels au builder, le texte produit doit toujours respecter l'ordre SQL : `SELECT … FROM … WHERE … ORDER BY … LIMIT … OFFSET …`.
- **Contrainte d'immuabilité** : une requête construite ne doit plus pouvoir être modifiée.
- **Contrainte de combinaison** : écrivez un **Directeur** qui propose des requêtes fréquentes (« produits en rupture de stock », « 10 produits les plus chers », « page *n* du catalogue » avec 20 produits par page).
- Expliquez en quelques lignes l'intérêt d'une API fluide (méthodes chaînées) et comment Kotlin permet d'en écrire une.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Builder, en faisant apparaître le Directeur.
2. Implémentez le Builder et le Directeur en Kotlin.
3. Tests :
    - Construisez la requête la plus simple (table seule) et vérifiez le texte produit (`SELECT * FROM produits`).
    - Construisez une requête avec colonnes, deux conditions, un tri descendant et une limite, et vérifiez le texte exact.
    - Appelez les méthodes du builder dans un ordre « désordonné » (limite avant table, tri avant conditions) et vérifiez que le texte produit respecte l'ordre SQL.
    - Vérifiez les trois requêtes du Directeur, dont la page 3 du catalogue (décalage de 40).
    - Cas limite : table absente, limite à 0, décalage sans limite, tri sur une colonne non sélectionnée : chaque cas doit lever une exception explicite.
    - Vérifiez qu'une requête construite est immuable (aucune méthode ne permet de la modifier).