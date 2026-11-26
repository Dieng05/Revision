# Abstract Factory — Création

## Rappel du patron
- **Intention** : fournir une interface pour créer des **familles d'objets liés** ou dépendants, sans préciser leurs classes concrètes.
- **Problème résolu** : sans ce patron, le client risque de mélanger des objets de familles différentes (par exemple un bouton sombre avec une case à cocher claire) et dépend directement de nombreuses classes concrètes.
- **Participants** :
    - **AbstractFactory** : l'interface qui déclare une méthode de création pour chaque type de produit de la famille.
    - **ConcreteFactory** : une implémentation qui crée tous les produits d'une même famille.
    - **AbstractProduct** : l'interface d'un type de produit (par exemple Bouton).
    - **ConcreteProduct** : un produit concret appartenant à une famille précise.
    - **Client** : le code qui n'utilise que les interfaces AbstractFactory et AbstractProduct.
- **Quand l'utiliser** :
    - Quand le système doit être indépendant de la façon dont ses produits sont créés.
    - Quand plusieurs objets doivent être utilisés **ensemble** et appartenir à la même famille.
    - Quand on veut pouvoir changer de famille entière d'un seul coup.

## Exercice 1 — Thèmes d'interface graphique (facile)

**Contexte** : une application de prise de notes propose un **thème clair** et un **thème sombre**. Chaque thème définit l'apparence de tous les composants de l'écran. Il ne faut jamais afficher un composant du thème clair dans une fenêtre en thème sombre. Le patron **Abstract Factory** garantit que tous les composants proviennent du même thème.

Vous devez modéliser un système de thèmes d'interface.

Une famille de composants contient :
- Un **Bouton** avec une opération `afficher()` qui décrit son apparence (**obligatoire**).
- Une **CaseACocher** avec une opération `afficher()` (**obligatoire**).
- Un **ChampTexte** avec une opération `afficher()` (**obligatoire**).

Il existe deux familles : **Clair** et **Sombre**.

- Une classe **Fenetre** (le client) reçoit une fabrique et construit ses trois composants avec elle, puis les affiche.
- **Contrainte** : la classe Fenetre ne doit connaître aucune classe concrète de composant.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Abstract Factory.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Créez une fenêtre avec la fabrique Claire et vérifiez que les trois composants sont du thème clair.
    - Créez une fenêtre avec la fabrique Sombre et vérifiez que les trois composants sont du thème sombre.
    - Vérifiez que changer de thème ne demande que de changer la fabrique passée à la fenêtre.

## Exercice 2 — Magasin de mobilier (moyen)

**Contexte** : un site de vente de meubles propose des collections complètes dans trois styles : **Moderne**, **Scandinave** et **Industriel**. Un client qui commande un salon doit recevoir des meubles d'un seul et même style. Chaque meuble a un prix et un matériau qui dépendent de son style. Le patron **Abstract Factory** permet de produire une collection cohérente.

Vous devez modéliser un système de création de collections de meubles.

Une famille de meubles contient :
- Une **Chaise** avec un prix et un matériau (**obligatoire**).
- Une **Table** avec un prix, un matériau et un nombre de places (**obligatoire**).
- Un **Canape** avec un prix, un matériau et un nombre de places (**obligatoire**).
- Une **Lampe** (**optionnelle** : le style Industriel n'en propose pas ; la méthode de création doit alors le signaler clairement, par exemple en renvoyant `null`).

Il existe trois familles : **Moderne** (verre et métal), **Scandinave** (bois clair), **Industriel** (acier et bois brut).

- Une classe **Salon** (le client) reçoit une fabrique, un nombre de chaises demandé, et crée une table, les chaises, un canapé et, si possible, une lampe.
- Le Salon calcule le **prix total** de la collection.
- **Contrainte** : le nombre de chaises demandé ne doit pas dépasser le nombre de places de la table.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Abstract Factory.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Créez un salon pour chacun des trois styles et vérifiez que tous les meubles ont le matériau du style choisi.
    - Vérifiez le calcul du prix total pour un salon Scandinave avec 4 chaises.
    - Vérifiez que le salon Industriel ne contient pas de lampe et que le prix total reste correct.
    - Cas limite : demandez plus de chaises que de places à la table et vérifiez qu'une exception est levée.
    - Cas limite : demandez 0 chaise et vérifiez que le salon est quand même créé.
    - Ajoutez un nouveau style (par exemple **Bohème**) et vérifiez que la classe Salon n'a pas été modifiée.

## Exercice 3 — Ennemis d'un jeu vidéo selon l'environnement (difficile)

**Contexte** : un jeu de plateforme comporte trois mondes : **Forêt**, **Désert** et **Glace**. Chaque monde possède sa propre famille d'ennemis (un soldat, un volant et un boss). Le jeu doit pouvoir changer de monde en cours de partie, et le niveau de difficulté choisi par le joueur modifie les points de vie de tous les ennemis créés. Il ne doit exister qu'**une seule fabrique par monde** dans tout le jeu.

Vous devez modéliser la création des ennemis d'un jeu.

Une famille d'ennemis contient :
- Un **Soldat** avec des points de vie, des dégâts et une opération `attaquer()` (**obligatoire**).
- Un **Volant** avec des points de vie, des dégâts, une altitude et une opération `attaquer()` (**obligatoire**).
- Un **Boss** avec des points de vie, des dégâts, une capacité spéciale propre au monde et une opération `attaquer()` (**obligatoire**).

Il existe trois familles : **Forêt**, **Désert**, **Glace**.

- **Contrainte de difficulté** : la difficulté (`FACILE`, `NORMAL`, `DIFFICILE`) multiplie les points de vie de chaque ennemi créé (×0,5, ×1, ×2). La difficulté est fixée au moment où on obtient la fabrique.
- **Contrainte de combinaison** : chaque fabrique concrète doit être un **Singleton** (une seule fabrique Forêt, une seule fabrique Désert, une seule fabrique Glace dans tout le jeu).
- **Contrainte d'extension** : un objet **GenerateurNiveau** (le client) reçoit un nom de monde sous forme de texte, obtient la bonne fabrique et génère une vague d'ennemis : *n* soldats, *m* volants et un boss.
- **Contrainte de validation** : un nom de monde inconnu, ou un nombre négatif de soldats ou de volants, doit être refusé.
- Expliquez en quelques lignes pourquoi le Singleton et l'Abstract Factory se combinent bien ici, et quelle difficulté pose la difficulté (paramètre variable) avec une fabrique unique.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Abstract Factory, en faisant apparaître la combinaison avec le Singleton.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Générez une vague dans chacun des trois mondes et vérifiez que tous les ennemis appartiennent au monde demandé.
    - Vérifiez que deux demandes de la fabrique Forêt renvoient la **même instance**.
    - Vérifiez les points de vie d'un soldat Désert en difficulté `FACILE`, `NORMAL` et `DIFFICILE`.
    - Vérifiez que le boss de chaque monde possède une capacité spéciale différente.
    - Générez une vague de 3 soldats, 2 volants et 1 boss, et vérifiez le nombre total d'ennemis.
    - Cas limite : une vague avec 0 soldat et 0 volant doit contenir uniquement le boss.
    - Cas limite : un monde inconnu (`"Volcan"`) ou un nombre de soldats négatif doit lever une exception.
    - Changez de monde en cours de partie (Forêt puis Glace) et vérifiez que les nouveaux ennemis appartiennent au nouveau monde.