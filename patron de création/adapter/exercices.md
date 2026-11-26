# Adapter — Structure

## Rappel du patron
- **Intention** : convertir l'interface d'une classe en une autre interface attendue par le client. L'adaptateur permet à des classes de fonctionner ensemble alors que leurs interfaces sont incompatibles.
- **Problème résolu** : sans ce patron, pour utiliser une classe existante (une bibliothèque externe, du code ancien) dont l'interface ne correspond pas, il faudrait modifier cette classe (souvent impossible) ou modifier tout le code client.
- **Participants** :
    - **Target** : l'interface attendue par le client.
    - **Adaptee** : la classe existante, dont l'interface est incompatible.
    - **Adapter** : la classe qui implémente Target et traduit les appels vers l'Adaptee.
    - **Client** : le code qui utilise uniquement l'interface Target.
- **Quand l'utiliser** :
    - Quand on veut réutiliser une classe existante dont l'interface ne convient pas.
    - Quand on intègre une bibliothèque externe que l'on ne peut pas modifier.
    - Quand on veut faire cohabiter plusieurs classes aux interfaces différentes derrière une interface commune.

## Exercice 1 — Lecteur de fichiers audio (facile)

**Contexte** : une application de musique sait lire les fichiers **MP3** grâce à son interface `LecteurAudio`. L'équipe souhaite lire aussi les fichiers **FLAC**, et utilise pour cela une bibliothèque externe dont la classe `DecodeurFlac` propose des méthodes aux noms et aux paramètres différents. La bibliothèque ne peut pas être modifiée. Le patron **Adapter** permet d'utiliser le décodeur FLAC comme un lecteur audio ordinaire.

Vous devez modéliser l'intégration du décodeur FLAC.

Le système contient :
- Une interface **LecteurAudio** avec les opérations `lire(nomFichier)` et `arreter()` (**obligatoire**).
- Une classe **LecteurMp3** qui implémente directement LecteurAudio (**obligatoire**).
- Une classe externe **DecodeurFlac** (que vous ne devez pas modifier) avec les opérations `ouvrirFichier(chemin)`, `demarrerDecodage()` et `fermerFlux()` (**obligatoire**).
- Un adaptateur **AdaptateurFlac** qui implémente LecteurAudio.
- **Contrainte** : la lecture d'un fichier FLAC doit appeler, dans l'ordre, `ouvrirFichier` puis `demarrerDecodage`.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Adapter.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Lisez un fichier MP3 et un fichier FLAC à travers la même interface LecteurAudio.
    - Vérifiez que la lecture FLAC appelle bien `ouvrirFichier` puis `demarrerDecodage`, dans cet ordre.
    - Vérifiez que `arreter()` appelle `fermerFlux()` sur le décodeur.
    - Placez un lecteur MP3 et un adaptateur FLAC dans une même liste et lisez tous les fichiers sans aucun test de type.

## Exercice 2 — Station météo et capteurs de température (moyen)

**Contexte** : une station météo connectée affiche la température de plusieurs capteurs. Son interface attend une température en **degrés Celsius**. Or l'entreprise a acheté des capteurs de trois fabricants différents : l'un renvoie des degrés **Fahrenheit**, un autre des **Kelvin**, et le troisième renvoie une valeur brute entière en **dixièmes de degré Celsius**. Les classes des fabricants ne peuvent pas être modifiées. Le patron **Adapter** permet d'unifier tous ces capteurs.

Vous devez modéliser l'intégration de capteurs hétérogènes.

Le système contient :
- Une interface **CapteurTemperature** avec `temperatureCelsius()` et `identifiant()` (**obligatoire**).
- Trois classes externes (à ne pas modifier) :
    - **CapteurAmericain** : `lireFahrenheit()` renvoie un `Double` (**obligatoire**).
    - **CapteurLabo** : `mesureKelvin()` renvoie un `Double` (**obligatoire**).
    - **CapteurEco** : `valeurBrute()` renvoie un `Int` en dixièmes de degré (par exemple `215` pour 21,5 °C) (**obligatoire**).
- Un adaptateur par capteur externe.
- Une classe **StationMeteo** (le client) qui contient une liste de capteurs et calcule la température **moyenne**, **minimale** et **maximale**.
- **Contrainte** : les températures affichées sont arrondies à une décimale.
- **Contrainte** : une température en Kelvin négative est physiquement impossible : l'adaptateur doit alors lever une exception explicite.
- **Optionnel** : réalisez l'un des adaptateurs sous forme d'**adaptateur de classe** (par héritage) et les autres sous forme d'**adaptateur d'objet** (par composition), puis expliquez en quelques lignes les avantages et inconvénients de chaque forme en Kotlin.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Adapter.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Vérifiez la conversion de chaque adaptateur avec des valeurs connues : 32 °F → 0 °C, 212 °F → 100 °C, 273,15 K → 0 °C, 215 → 21,5 °C.
    - Ajoutez trois capteurs de types différents à la station et vérifiez la moyenne, le minimum et le maximum.
    - Vérifiez l'arrondi à une décimale.
    - Cas limite : une valeur Kelvin négative doit lever une exception.
    - Cas limite : une station sans capteur doit gérer le calcul de la moyenne sans planter (exception explicite ou valeur nulle : justifiez votre choix).
    - Vérifiez que la classe StationMeteo ne contient aucune référence aux classes des fabricants.

## Exercice 3 — Passerelles de paiement d'une boutique en ligne (difficile)

**Contexte** : une boutique en ligne utilise sa propre interface de paiement. Elle veut proposer trois prestataires externes : **PayFast**, **CarteSecure** et **CryptoPay**. Chaque prestataire possède sa propre API : noms de méthodes différents, montants en centimes ou en euros, codes de retour différents (booléen, code numérique, chaîne de caractères). Le client choisit son moyen de paiement au moment de payer. Le patron **Adapter** permet de traiter tous les prestataires de la même façon.

Vous devez modéliser l'intégration de plusieurs prestataires de paiement.

Le système contient :
- Une interface **ProcesseurPaiement** avec :
    - `payer(montantEuros: Double, referenceCommande: String)` qui renvoie un **ResultatPaiement** (succès ou échec, identifiant de transaction, message) (**obligatoire**) ;
    - `rembourser(identifiantTransaction: String, montantEuros: Double)` qui renvoie un ResultatPaiement (**obligatoire**).
- Trois classes externes (à ne pas modifier) :
    - **PayFastApi** : `envoyerPaiement(centimes: Long, ref: String): Boolean` et `annuler(ref: String): Boolean`.
    - **CarteSecureApi** : `debiter(montant: Double, devise: String, ref: String): Int` qui renvoie `0` en cas de succès et un code d'erreur sinon (`51` = solde insuffisant, `54` = carte expirée) ; `crediter(montant: Double, ref: String): Int`.
    - **CryptoPayApi** : `transfer(amountInEuro: String, orderId: String): String` qui renvoie `"OK:<id>"` ou `"ERR:<message>"` ; **aucune opération de remboursement**.
- Un adaptateur par prestataire.
- **Contrainte de conversion** : les montants doivent être convertis correctement (euros vers centimes, nombre vers texte), sans erreur d'arrondi (par exemple 19,99 € doit donner exactement 1999 centimes).
- **Contrainte de traduction des erreurs** : chaque code de retour externe doit être traduit en un ResultatPaiement avec un message compréhensible en français.
- **Contrainte** : le remboursement via CryptoPay n'est pas pris en charge : l'adaptateur doit renvoyer un échec explicite, sans planter.
- **Contrainte de validation** : un montant nul ou négatif doit être refusé **avant** tout appel au prestataire.
- **Contrainte de combinaison** : écrivez une **fabrique** (patron Factory Method ou fabrique simple) qui renvoie le bon adaptateur à partir du nom du prestataire choisi par le client.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Adapter, en faisant apparaître les trois adaptateurs et la fabrique.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Effectuez un paiement réussi avec chacun des trois prestataires à travers l'interface ProcesseurPaiement.
    - Vérifiez que PayFast reçoit exactement `1999` centimes pour un paiement de 19,99 €, et `1` centime pour 0,01 €.
    - Simulez les codes `51` et `54` de CarteSecure et vérifiez les messages d'erreur traduits.
    - Simulez une réponse `"ERR:..."` de CryptoPay et vérifiez que le résultat est un échec avec un message.
    - Vérifiez qu'un remboursement CryptoPay renvoie un échec explicite.
    - Cas limite : un montant de 0 € ou de -5 € doit être refusé, et l'API externe ne doit **pas** avoir été appelée.
    - Vérifiez que la fabrique renvoie le bon adaptateur pour chaque nom, et lève une exception pour un prestataire inconnu.