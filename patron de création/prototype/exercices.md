# Prototype — Création

## Rappel du patron
- **Intention** : créer de nouveaux objets en **copiant** (clonant) un objet existant, appelé prototype, plutôt qu'en les construisant à partir de zéro.
- **Problème résolu** : sans ce patron, créer un objet identique à un autre oblige à connaître sa classe concrète et à recopier ses attributs un par un, ce qui est long, fragile et parfois impossible (attributs privés). La création à partir de zéro peut aussi être coûteuse.
- **Participants** :
    - **Prototype** : l'interface qui déclare l'opération de clonage.
    - **ConcretePrototype** : la classe qui implémente le clonage en copiant son propre état.
    - **Client** : le code qui crée de nouveaux objets en demandant à un prototype de se cloner.
    - **PrototypeRegistry** (optionnel) : un registre qui stocke des prototypes prêts à l'emploi, identifiés par une clé.
- **Quand l'utiliser** :
    - Quand la création d'un objet est coûteuse et qu'une copie est plus rapide.
    - Quand on veut produire de nombreuses variantes proches d'un même objet.
    - Quand le code ne doit pas dépendre des classes concrètes des objets à copier.

## Exercice 1 — Formes géométriques d'un logiciel de dessin (facile)

**Contexte** : dans un logiciel de dessin, l'utilisateur peut sélectionner une forme et la dupliquer avec le raccourci « Copier-Coller ». Le logiciel ne doit pas avoir besoin de connaître le type exact de la forme pour la dupliquer. Le patron **Prototype** permet à chaque forme de se cloner elle-même.

Vous devez modéliser un système de duplication de formes.

Le système contient :
- Une interface ou classe abstraite **Forme** avec une position (x, y), une couleur et une opération `cloner()` (**obligatoire**).
- Un **Cercle** avec un rayon (**obligatoire**).
- Un **Rectangle** avec une largeur et une hauteur (**obligatoire**).
- Un **Triangle** avec trois côtés (**obligatoire**).
- Une opération `aire()` pour chaque forme.

- **Contrainte** : modifier la copie (par exemple sa couleur ou sa position) ne doit pas modifier l'original.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Prototype.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Clonez un cercle et vérifiez que la copie a le même rayon, la même couleur et la même position.
    - Vérifiez que la copie est un **objet différent** de l'original (comparaison par référence).
    - Modifiez la couleur et la position de la copie et vérifiez que l'original n'a pas changé.
    - Placez plusieurs formes de types différents dans une liste, clonez toute la liste sans test de type et vérifiez que chaque copie a le bon type et la bonne aire.

## Exercice 2 — Modèles de questionnaires (moyen)

**Contexte** : une plateforme de sondages permet de créer des questionnaires à partir de modèles (satisfaction client, inscription à un événement, évaluation d'un cours). Un questionnaire contient une liste de questions, et chaque question contient une liste de réponses possibles. Quand un utilisateur crée un questionnaire à partir d'un modèle puis le modifie, le modèle ne doit jamais être altéré. Le patron **Prototype** permet de partir d'une copie du modèle, à condition de faire une **copie profonde**.

Vous devez modéliser un système de duplication de questionnaires.

Le système contient :
- Un **Questionnaire** avec un titre, une description et une liste de questions (**obligatoires**).
- Une **Question** avec un intitulé, un type (`CHOIX_UNIQUE`, `CHOIX_MULTIPLE`, `TEXTE_LIBRE`) et une liste de réponses possibles (**obligatoires** ; la liste est vide pour le texte libre).
- Une date de création (**obligatoire**) : la copie doit recevoir la **date du moment du clonage**, et non celle de l'original.
- Un identifiant unique (**obligatoire**) : la copie doit recevoir un **nouvel identifiant**.
- Une opération `cloner()` sur le questionnaire et sur la question.
- **Contrainte** : rédigez quelques lignes qui expliquent la différence entre une **copie superficielle** et une **copie profonde**, et pourquoi la copie superficielle pose problème ici.
- **Contrainte** : expliquez pourquoi la méthode `copy()` des `data class` Kotlin ne suffit pas à elle seule dans ce cas.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Prototype.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Clonez un questionnaire de satisfaction et vérifiez que le titre, la description et toutes les questions sont identiques.
    - Vérifiez que l'identifiant de la copie est différent de celui de l'original.
    - Ajoutez une question à la copie et vérifiez que l'original a toujours le même nombre de questions.
    - Ajoutez une réponse possible à une question de la copie et vérifiez que la question correspondante de l'original n'a pas changé (preuve de copie profonde).
    - Modifiez l'intitulé d'une question de la copie et vérifiez l'indépendance avec l'original.
    - Cas limite : clonez un questionnaire sans aucune question et vérifiez que la copie est valide.

## Exercice 3 — Catalogue de configurations de voitures (difficile)

**Contexte** : un concessionnaire automobile propose, pour chaque modèle, des configurations de référence (« Base », « Confort », « Sport »). Lorsqu'un client personnalise sa voiture, le vendeur part de la configuration de référence la plus proche, la copie et la modifie. Les configurations de référence sont stockées dans un **registre** et ne doivent jamais être modifiées par erreur. Le patron **Prototype**, associé à un registre de prototypes, répond à ce besoin.

Vous devez modéliser un registre de configurations de voitures.

Le système contient :
- Une **Voiture** avec un modèle, une couleur, une motorisation, un prix de base (**obligatoires**) et une liste d'options (GPS, toit ouvrant, sièges chauffants…) (**optionnelle**).
- Une **Motorisation** avec un type (`ESSENCE`, `DIESEL`, `ELECTRIQUE`, `HYBRIDE`) et une puissance en chevaux (**obligatoire**) : il s'agit d'un objet à part entière qui doit lui aussi être cloné.
- Une **Option** avec un nom et un prix.
- Un **RegistreConfigurations** qui :
    - enregistre un prototype sous une clé (par exemple `"clio-sport"`) ;
    - renvoie **toujours une copie** du prototype demandé, jamais le prototype lui-même ;
    - permet de supprimer un prototype ;
    - liste les clés disponibles.
- **Contrainte de validation** : enregistrer un prototype sous une clé déjà utilisée doit être refusé ; demander une clé inconnue doit lever une exception explicite.
- **Contrainte** : le prix total d'une voiture est son prix de base plus le prix de ses options.
- **Contrainte de combinaison** : le registre doit être **unique** dans l'application (patron **Singleton**).
- **Contrainte d'extension** : ajoutez un type **VoitureUtilitaire** (avec un volume de chargement en m³) qui hérite de Voiture et se clone correctement, sans modifier le registre.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Prototype, en faisant apparaître le registre et la combinaison avec le Singleton.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Enregistrez trois configurations de référence et vérifiez la liste des clés.
    - Demandez deux fois la même configuration et vérifiez que vous obtenez **deux objets différents**, tous deux différents du prototype enregistré.
    - Ajoutez une option à une copie et vérifiez que le prototype du registre n'a pas changé.
    - Modifiez la puissance de la motorisation d'une copie et vérifiez que la motorisation du prototype n'a pas changé.
    - Vérifiez le calcul du prix total après l'ajout de deux options.
    - Cas limite : clé déjà utilisée, clé inconnue, suppression d'une clé inexistante : vérifiez les comportements attendus.
    - Enregistrez une VoitureUtilitaire, demandez-en une copie et vérifiez qu'elle est bien du type VoitureUtilitaire avec le bon volume.
    - Vérifiez que deux accès au registre renvoient la même instance.