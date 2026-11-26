# Proxy — Structure

## Rappel du patron
- **Intention** : fournir un **substitut** (ou intermédiaire) d'un objet afin de contrôler l'accès à cet objet.
- **Problème résolu** : sans ce patron, le client accède directement à l'objet réel, même quand cet accès devrait être retardé (objet coûteux à créer), contrôlé (droits d'accès), optimisé (mise en cache) ou tracé (journalisation). Ajouter ces contrôles dans l'objet réel ou dans chaque client mélangerait les responsabilités.
- **Participants** :
    - **Subject** : l'interface commune à l'objet réel et au proxy.
    - **RealSubject** : l'objet réel, qui effectue le vrai travail.
    - **Proxy** : l'intermédiaire qui implémente Subject, garde une référence vers le RealSubject et contrôle l'accès à celui-ci.
    - **Client** : le code qui utilise l'interface Subject sans savoir s'il parle au proxy ou à l'objet réel.
- **Quand l'utiliser** :
    - **Proxy virtuel** : retarder la création d'un objet coûteux jusqu'à ce qu'on en ait vraiment besoin.
    - **Proxy de protection** : contrôler les droits d'accès à un objet.
    - **Proxy de cache** ou **proxy distant** : éviter des appels répétés ou coûteux vers un service.

## Exercice 1 — Chargement d'images d'une galerie (facile)

**Contexte** : une galerie photo en ligne affiche une liste de 200 miniatures. Charger toutes les images en haute définition dès l'ouverture de la page prendrait beaucoup de temps et de mémoire, alors que l'utilisateur n'en ouvrira que quelques-unes. Le patron **Proxy** (proxy virtuel) permet de ne charger une image que lorsqu'on veut vraiment l'afficher.

Vous devez modéliser le chargement différé des images.

Le système contient :
- Une interface **Image** avec `afficher()` et `nomFichier()` (**obligatoire**).
- Une classe **ImageHauteDefinition** (objet réel) dont le constructeur simule un chargement long (affichage d'un message « Chargement de … ») (**obligatoire**).
- Une classe **ProxyImage** qui implémente Image (**obligatoire**).
- **Contrainte** : l'image réelle ne doit être créée qu'au **premier** appel à `afficher()`, et une seule fois.
- **Contrainte** : `nomFichier()` doit fonctionner sans charger l'image réelle.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Proxy.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Créez une galerie de 5 proxys et vérifiez qu'**aucune** image réelle n'a été chargée.
    - Appelez `nomFichier()` sur chaque proxy et vérifiez qu'aucune image n'a été chargée.
    - Affichez une image et vérifiez qu'elle a été chargée exactement une fois.
    - Affichez la même image trois fois et vérifiez que le chargement n'a eu lieu qu'une seule fois.

## Exercice 2 — Accès sécurisé à un compte bancaire (moyen)

**Contexte** : une application bancaire permet à plusieurs types d'utilisateurs d'accéder aux comptes clients : le **titulaire** du compte, un **conseiller** bancaire et un **auditeur**. Chacun n'a pas les mêmes droits. Le compte lui-même ne doit pas gérer ces vérifications : il ne fait que les opérations bancaires. Le patron **Proxy** (proxy de protection) permet de contrôler les droits avant chaque opération.

Vous devez modéliser l'accès sécurisé à un compte bancaire.

Le système contient :
- Une interface **CompteBancaire** avec `consulterSolde()`, `deposer(montant)`, `retirer(montant)` et `historique()` (**obligatoire**).
- Une classe **CompteReel** (objet réel) avec un numéro, un titulaire, un solde et un historique des opérations (**obligatoire**).
- Une classe **Utilisateur** avec un nom et un rôle (`TITULAIRE`, `CONSEILLER`, `AUDITEUR`) (**obligatoire**).
- Une classe **ProxyCompte** qui reçoit l'utilisateur connecté et contrôle les droits selon ce tableau :

| Opération | Titulaire | Conseiller | Auditeur |
|---|---|---|---|
| Consulter le solde | oui | oui | oui |
| Déposer | oui | oui | non |
| Retirer | oui | non | non |
| Voir l'historique | oui | oui | oui |

- **Contrainte** : un utilisateur de rôle `TITULAIRE` n'a des droits que sur **son propre** compte (son nom doit correspondre au titulaire du compte).
- **Contrainte** : une opération interdite doit lever une exception explicite qui indique le rôle et l'opération refusée, et le compte réel ne doit pas être modifié.
- **Contrainte** : un retrait supérieur au solde est refusé par le compte réel (cette règle métier n'est **pas** de la responsabilité du proxy).
- **Optionnel** : le proxy enregistre chaque tentative d'accès refusée dans une liste consultable.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Proxy.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Pour chaque rôle, testez les quatre opérations et vérifiez qu'elles sont autorisées ou refusées selon le tableau.
    - Vérifiez qu'un titulaire ne peut pas retirer de l'argent sur le compte d'une autre personne.
    - Vérifiez qu'après une opération refusée, le solde et l'historique du compte réel sont inchangés.
    - Cas limite : un retrait supérieur au solde par le titulaire doit être refusé par le compte réel (et non par le proxy).
    - Cas limite : un dépôt de 0 € ou d'un montant négatif doit être refusé.
    - Si vous avez réalisé l'option, vérifiez que les tentatives refusées sont bien enregistrées.

## Exercice 3 — Service météo distant avec cache et quotas (difficile)

**Contexte** : une application de randonnée affiche la météo des lieux de départ. Elle interroge un **service météo distant** qui est lent (chaque appel prend du temps) et **payant** : l'abonnement autorise un nombre limité d'appels par jour. Plusieurs écrans de l'application demandent souvent la météo des mêmes villes. Le patron **Proxy** (proxy de cache) permet de réduire les appels réels, de respecter le quota et de garder une interface identique pour l'application.

Vous devez modéliser l'accès au service météo.

Le système contient :
- Une classe **Meteo** avec une ville, une température, une description et l'heure de la mesure (**obligatoire**).
- Une interface **ServiceMeteo** avec `meteoActuelle(ville: String): Meteo` (**obligatoire**).
- Une classe **ServiceMeteoDistant** (objet réel) qui simule un appel lent et compte le nombre d'appels réels effectués (**obligatoire**).
- Une classe **ProxyMeteo** qui implémente ServiceMeteo et ajoute :
    - **Cache** : une réponse est conservée pendant une durée de validité (par exemple 10 minutes) ; pendant cette durée, une nouvelle demande pour la même ville ne déclenche pas d'appel réel.
    - **Normalisation** : `"Grenoble"`, `"grenoble"` et `" GRENOBLE "` désignent la même ville dans le cache.
    - **Quota** : au-delà de *n* appels réels dans la journée, le proxy renvoie la dernière donnée en cache si elle existe (même expirée), sinon il lève une exception explicite.
    - **Statistiques** : nombre de demandes totales, nombre de réponses servies depuis le cache, nombre d'appels réels.
- **Contrainte de testabilité** : pour tester l'expiration du cache sans attendre 10 minutes, l'heure courante doit être fournie au proxy par un objet **Horloge** que l'on peut remplacer dans les tests. Expliquez ce choix en quelques lignes.
- **Contrainte de validation** : un nom de ville vide doit être refusé **sans** appel au service réel.
- **Contrainte de combinaison** : ajoutez un **décorateur** de journalisation (patron Decorator) qui enregistre chaque demande et son temps de réponse, et qui peut envelopper indifféremment le service réel ou le proxy. Expliquez en quelques lignes la différence d'intention entre un Proxy et un Decorator, alors que leurs structures se ressemblent.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Proxy, en faisant apparaître l'Horloge et le décorateur de journalisation.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Demandez deux fois la météo de Grenoble à quelques secondes d'intervalle et vérifiez qu'il n'y a eu qu'**un** appel réel.
    - Demandez `"Grenoble"`, `"grenoble"` puis `" GRENOBLE "` et vérifiez qu'il n'y a eu qu'un appel réel.
    - En avançant l'horloge simulée de 11 minutes, vérifiez qu'une nouvelle demande déclenche un nouvel appel réel.
    - Avec un quota de 2 appels, demandez trois villes différentes et vérifiez que la troisième lève une exception ; puis, une fois le quota atteint, vérifiez qu'une ville déjà en cache (même expirée) est encore servie.
    - Vérifiez les statistiques (demandes totales, réponses du cache, appels réels) après une série de demandes.
    - Cas limite : un nom de ville vide ou composé d'espaces doit être refusé, et le compteur d'appels réels doit rester inchangé.
    - Enveloppez le proxy dans le décorateur de journalisation et vérifiez que chaque demande est enregistrée, y compris celles servies par le cache.