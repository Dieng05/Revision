# Singleton — Création

## Rappel du patron
- **Intention** : garantir qu'une classe ne possède qu'une seule instance et fournir un point d'accès global à cette instance.
- **Problème résolu** : sans ce patron, plusieurs parties du programme peuvent créer leur propre instance d'une ressource qui devrait être unique (journal, configuration, connexion), ce qui provoque des incohérences, des doublons et un gaspillage de ressources.
- **Participants** :
    - **Singleton** : la classe qui contrôle sa propre instanciation, empêche toute création externe et expose l'instance unique.
    - **Client** : tout code qui récupère l'instance unique via le point d'accès fourni par le Singleton.
- **Quand l'utiliser** :
    - Quand une ressource doit être partagée par toute l'application (journal, configuration, cache global).
    - Quand la création de l'objet est coûteuse et qu'une seule instance suffit.
    - Quand il faut un point d'accès unique et contrôlé à un service.

## Exercice 1 — Journal d'événements de l'application (facile)

**Contexte** : une application de gestion de bibliothèque doit enregistrer tous ses événements (connexion d'un utilisateur, emprunt d'un livre, erreur) dans un journal unique. Si chaque module créait son propre journal, les messages seraient dispersés et l'ordre chronologique perdu. Le patron **Singleton** garantit que tous les modules écrivent dans le même journal.

Vous devez modéliser un journal d'événements unique pour toute l'application.

Le journal contient :
- Une liste de messages enregistrés (**obligatoire**), conservée dans l'ordre d'arrivée.
- Un niveau pour chaque message : `INFO`, `AVERTISSEMENT` ou `ERREUR` (**obligatoire**).
- Une opération pour ajouter un message avec son niveau.
- Une opération pour afficher tous les messages.
- Une opération pour compter les messages d'un niveau donné.
- **Contrainte** : il doit être impossible de créer un second journal depuis l'extérieur de la classe.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Singleton appliqué au journal.
2. Implémentez le journal en Kotlin.
3. Tests :
    - Récupérez le journal depuis deux endroits différents du code et vérifiez qu'il s'agit bien de la **même instance** (comparaison par référence).
    - Ajoutez des messages depuis une première référence, puis vérifiez qu'ils sont visibles depuis une seconde référence.
    - Vérifiez que les messages sont restitués **dans l'ordre d'ajout**.
    - Ajoutez des messages de niveaux différents et vérifiez le résultat du comptage par niveau.
    - Cas limite : vérifiez le comptage et l'affichage lorsque le journal est vide.

## Exercice 2 — Gestionnaire de configuration (moyen)

**Contexte** : une application de réservation de salles de sport lit ses paramètres (nom de l'application, langue, nombre maximal de réservations par utilisateur, mode maintenance) au démarrage. Ces paramètres doivent être identiques partout dans l'application et ne doivent être chargés qu'**une seule fois**, car le chargement est coûteux. Le patron **Singleton** permet de centraliser cette configuration.

Vous devez modéliser un gestionnaire de configuration unique.

Le gestionnaire contient :
- Le nom de l'application (**obligatoire**).
- La langue (**obligatoire**, valeur par défaut : `fr`).
- Le nombre maximal de réservations par utilisateur (**obligatoire**, entier strictement positif, valeur par défaut : `3`).
- Le mode maintenance (**optionnel**, désactivé par défaut).
- Un compteur du nombre de chargements effectués.
- Une opération pour lire un paramètre et une opération pour en modifier un.
- Une opération pour réinitialiser tous les paramètres à leurs valeurs par défaut.
- **Contrainte** : l'instance ne doit être créée qu'au **premier accès** (initialisation paresseuse), et le chargement des paramètres ne doit avoir lieu qu'une seule fois.
- **Contrainte** : une modification avec une valeur invalide (par exemple un nombre de réservations négatif ou nul) doit être refusée avec une exception explicite.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Singleton appliqué au gestionnaire de configuration.
2. Implémentez le gestionnaire de configuration en Kotlin.
3. Tests :
    - Vérifiez que plusieurs accès renvoient la même instance.
    - Vérifiez que le compteur de chargements vaut **1** après plusieurs accès successifs.
    - Vérifiez les valeurs par défaut au premier accès.
    - Modifiez la langue depuis une référence et vérifiez la nouvelle valeur depuis une autre référence.
    - Activez le mode maintenance et vérifiez que le changement est visible partout.
    - Cas limite : tentez de fixer le nombre maximal de réservations à `0` puis à `-2`, et vérifiez qu'une exception est levée et que l'ancienne valeur est conservée.
    - Vérifiez que la réinitialisation remet toutes les valeurs par défaut **sans créer de nouvelle instance**.

## Exercice 3 — Pool de connexions à une base de données (difficile)

**Contexte** : une application bancaire en ligne reçoit de nombreuses requêtes en parallèle. Ouvrir une connexion à la base de données pour chaque requête est trop lent. On utilise donc un **pool** qui contient un nombre limité de connexions réutilisables. Ce pool doit être **unique** et rester correct même quand plusieurs threads l'utilisent en même temps.

Vous devez modéliser un pool de connexions unique et sûr en environnement multi-thread.

Le système contient :
- Une classe **Connexion** avec un identifiant unique et un état (libre ou occupée) (**obligatoire**).
- Le **pool**, qui contient un nombre fixe de connexions, par exemple 5 (**obligatoire**).
- Une opération pour **emprunter** une connexion libre.
- Une opération pour **rendre** une connexion au pool.
- Une opération qui indique le nombre de connexions libres.
- **Contrainte** : le pool doit être un Singleton **thread-safe** : même si plusieurs threads y accèdent en même temps lors du premier appel, une seule instance doit être créée.
- **Contrainte** : deux threads ne doivent jamais obtenir la même connexion en même temps.
- **Contrainte** : si aucune connexion n'est libre, l'emprunt doit lever une exception explicite (ou renvoyer une valeur nulle : justifiez votre choix).
- **Contrainte** : rendre une connexion qui n'appartient pas au pool, ou qui est déjà libre, doit être refusé.
- Expliquez par écrit (quelques lignes) la différence entre une initialisation paresseuse synchronisée et l'utilisation d'un `object` Kotlin, et justifiez la solution retenue.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Singleton appliqué au pool, en faisant apparaître la classe Connexion.
2. Implémentez le pool de connexions en Kotlin.
3. Tests :
    - Lancez plusieurs threads (au moins 10) qui récupèrent le pool simultanément, et vérifiez qu'ils obtiennent tous **la même instance**.
    - Empruntez toutes les connexions une par une, puis vérifiez que le nombre de connexions libres vaut 0.
    - Cas limite : tentez un emprunt supplémentaire quand le pool est vide et vérifiez le comportement attendu.
    - Rendez une connexion puis vérifiez qu'elle peut être empruntée à nouveau.
    - Cas limite : rendez deux fois la même connexion, ou une connexion créée hors du pool, et vérifiez le refus.
    - Lancez plusieurs threads qui empruntent et rendent des connexions en boucle, et vérifiez qu'à la fin le nombre de connexions libres est revenu à sa valeur initiale et qu'aucune connexion n'a été donnée à deux threads à la fois.