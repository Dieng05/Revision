# Composite — Structure

## Rappel du patron
- **Intention** : composer des objets en **structures arborescentes** pour représenter des hiérarchies partie-tout, et permettre au client de traiter de la même façon les objets simples et les groupes d'objets.
- **Problème résolu** : sans ce patron, le client doit sans cesse distinguer les éléments simples des conteneurs (avec des tests de type), et écrire du code récursif compliqué pour parcourir la hiérarchie.
- **Participants** :
    - **Component** : l'interface commune aux éléments simples et aux conteneurs.
    - **Leaf** : un élément simple, qui n'a pas d'enfants.
    - **Composite** : un conteneur qui stocke des enfants (feuilles ou autres composites) et délègue les opérations à ses enfants.
    - **Client** : le code qui manipule tous les éléments à travers l'interface Component.
- **Quand l'utiliser** :
    - Quand on doit représenter une hiérarchie partie-tout (arbre).
    - Quand le client doit traiter de la même manière un élément seul et un groupe d'éléments.
    - Quand une opération doit s'appliquer récursivement à toute une arborescence.

## Exercice 1 — Système de fichiers (facile)

**Contexte** : un explorateur de fichiers doit afficher l'arborescence d'un disque et calculer la taille d'un dossier. Un dossier peut contenir des fichiers et d'autres dossiers, eux-mêmes contenant des fichiers, et ainsi de suite. Le patron **Composite** permet de calculer la taille d'un fichier ou d'un dossier entier avec la même opération.

Vous devez modéliser un système de fichiers.

Le système contient :
- Une interface **ElementSysteme** avec un nom, une opération `taille()` en kilo-octets et une opération `afficher(indentation)` (**obligatoire**).
- Un **Fichier** avec un nom et une taille fixe (**obligatoire**).
- Un **Dossier** avec un nom et une liste d'éléments (fichiers ou dossiers) (**obligatoire**).
- Des opérations pour ajouter et retirer un élément d'un dossier.
- **Contrainte** : la taille d'un dossier est la somme des tailles de son contenu ; un dossier vide a une taille de 0.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Composite.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Créez un dossier `Documents` contenant deux fichiers et un sous-dossier `Photos` contenant trois fichiers, puis vérifiez la taille totale.
    - Vérifiez que `taille()` s'appelle de la même façon sur un fichier et sur un dossier.
    - Vérifiez l'affichage indenté de l'arborescence.
    - Retirez un fichier et vérifiez que la taille du dossier est mise à jour.
    - Cas limite : vérifiez qu'un dossier vide a une taille de 0.

## Exercice 2 — Organigramme d'une entreprise (moyen)

**Contexte** : une entreprise veut calculer sa masse salariale par service et afficher son organigramme. Chaque manager encadre des employés et éventuellement d'autres managers. Le directeur général est au sommet. Le patron **Composite** permet de calculer la masse salariale d'un employé seul, d'une équipe ou de toute l'entreprise de la même façon.

Vous devez modéliser l'organigramme d'une entreprise.

Le système contient :
- Une interface **Collaborateur** avec un nom, un poste, un salaire mensuel et les opérations suivantes (**obligatoire**) :
    - `masseSalariale()` : son salaire plus celui de toutes les personnes qu'il encadre ;
    - `effectif()` : le nombre total de personnes (lui compris) ;
    - `afficher()` : l'organigramme indenté.
- Un **Employe** (feuille), qui n'encadre personne.
- Un **Manager** (composite), qui a lui aussi un salaire et encadre une liste de collaborateurs.
- Une opération de **recherche** qui renvoie un collaborateur à partir de son nom, n'importe où dans la hiérarchie (**optionnelle** : renvoie `null` si personne n'est trouvé).
- **Contrainte** : un salaire négatif doit être refusé.
- **Contrainte** : un manager ne peut pas s'ajouter lui-même dans son équipe.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Composite.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Construisez un organigramme à trois niveaux : un directeur, deux managers, et deux ou trois employés par manager.
    - Vérifiez la masse salariale et l'effectif de chaque manager, puis de toute l'entreprise.
    - Vérifiez que la masse salariale d'un employé seul est égale à son salaire.
    - Recherchez un employé situé au troisième niveau et vérifiez qu'il est trouvé.
    - Cas limite : recherchez un nom inexistant et vérifiez le résultat `null`.
    - Cas limite : un manager sans équipe doit avoir un effectif de 1.
    - Cas limite : un salaire négatif et l'ajout d'un manager dans sa propre équipe doivent être refusés.

## Exercice 3 — Panier d'une boutique en ligne avec lots (difficile)

**Contexte** : une boutique de matériel informatique vend des produits à l'unité, mais aussi des **lots** (par exemple un « Pack Gamer » contenant une souris, un clavier et un casque). Un lot peut lui-même contenir d'autres lots (un « Pack Streamer » contient le « Pack Gamer », une webcam et un micro). Chaque lot bénéficie d'une **remise** sur le prix de son contenu. Le panier du client peut contenir des produits et des lots. Le patron **Composite** permet de calculer le prix de n'importe quel élément du panier de la même façon.

Vous devez modéliser le panier d'une boutique en ligne.

Le système contient :
- Une interface **ArticlePanier** avec un nom, une opération `prix()`, une opération `poids()` en kg et une opération `nombreProduits()` (nombre de produits unitaires contenus) (**obligatoire**).
- Un **Produit** (feuille) avec un nom, un prix unitaire, un poids et une quantité (**obligatoire**).
- Un **Lot** (composite) avec un nom, un pourcentage de remise entre 0 et 50 % et une liste d'articles (**obligatoire**). Le prix d'un lot est la somme des prix de son contenu, moins la remise.
- Un **Panier** (le client) qui contient des articles et calcule le total, les frais de livraison et le montant à payer.
- **Contrainte de livraison** : les frais de livraison valent 5 € si le poids total est inférieur à 2 kg, 10 € sinon, et sont **offerts** à partir de 100 € d'achat.
- **Contrainte de validation** :
    - une remise hors de l'intervalle [0 ; 50] doit être refusée ;
    - une quantité nulle ou négative doit être refusée ;
    - un lot ne peut pas se contenir lui-même, **ni directement, ni indirectement** (par exemple A contient B, et on essaie d'ajouter A dans B) : une telle opération doit être refusée pour éviter une boucle infinie.
- **Contrainte de combinaison** : les lots standards de la boutique (« Pack Gamer », « Pack Streamer ») doivent être construits à l'aide d'un **Builder** qui permet d'ajouter des articles un par un et de fixer la remise.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Composite, en faisant apparaître le Panier et le Builder de lots.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Vérifiez le prix d'un produit à l'unité avec une quantité de 3.
    - Construisez le « Pack Gamer » avec une remise de 10 % et vérifiez son prix.
    - Construisez le « Pack Streamer » (qui contient le « Pack Gamer ») avec une remise de 15 %, et vérifiez que les deux remises s'appliquent chacune à son niveau.
    - Vérifiez `nombreProduits()` et `poids()` sur un lot imbriqué.
    - Vérifiez les frais de livraison pour un panier de 1,5 kg à 40 €, pour un panier de 3 kg à 60 €, puis pour un panier à 120 €.
    - Cas limite : une remise de 60 % ou de -5 % doit être refusée.
    - Cas limite : ajouter un lot dans lui-même, puis créer une boucle indirecte entre deux lots : chaque cas doit être refusé.
    - Cas limite : vérifiez qu'un lot vide a un prix de 0.