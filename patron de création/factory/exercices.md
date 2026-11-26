# Factory Method — Création

## Rappel du patron
- **Intention** : définir une interface pour créer un objet, mais laisser les sous-classes décider quelle classe concrète instancier.
- **Problème résolu** : sans ce patron, le code client contient des `new` (ou des `when`) vers des classes concrètes. Ajouter un nouveau type oblige alors à modifier le code client à plusieurs endroits, ce qui viole le principe ouvert/fermé.
- **Participants** :
    - **Product** : l'interface commune des objets créés.
    - **ConcreteProduct** : une implémentation concrète du produit.
    - **Creator** : la classe (souvent abstraite) qui déclare la méthode de fabrication et qui contient la logique métier utilisant le produit.
    - **ConcreteCreator** : la sous-classe qui redéfinit la méthode de fabrication pour renvoyer un ConcreteProduct précis.
- **Quand l'utiliser** :
    - Quand une classe ne peut pas savoir à l'avance quel type exact d'objet elle doit créer.
    - Quand on veut que les sous-classes choisissent les objets à créer.
    - Quand on veut pouvoir ajouter de nouveaux types sans modifier le code existant.

## Exercice 1 — Envoi de notifications (facile)

**Contexte** : une application de livraison de repas doit prévenir ses clients quand leur commande change d'état. Selon la préférence du client, la notification est envoyée par e-mail, par SMS ou par notification push. Le code qui gère la commande ne doit pas dépendre du type de notification utilisé. Le patron **Factory Method** permet de déléguer la création de la notification à des sous-classes.

Vous devez modéliser un système d'envoi de notifications.

Le système contient :
- Une interface **Notification** avec une opération `envoyer(destinataire, message)` (**obligatoire**).
- Trois notifications concrètes : **NotificationEmail**, **NotificationSms**, **NotificationPush** (**obligatoires**).
- Un créateur abstrait **ServiceNotification** qui déclare la méthode de fabrication `creerNotification()` et une opération `notifier(destinataire, message)` qui utilise la notification créée.
- Un créateur concret par type de notification.
- **Contrainte** : la méthode `notifier` ne doit contenir aucune référence à une classe concrète de notification.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Factory Method.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Pour chacun des trois créateurs concrets, appelez `notifier` et vérifiez que le bon type de notification a été créé.
    - Vérifiez que le message envoyé contient bien le destinataire et le texte transmis.
    - Vérifiez qu'une liste de créateurs différents peut être parcourue avec le même code client, sans aucun test de type.

## Exercice 2 — Transport de marchandises (moyen)

**Contexte** : une entreprise de logistique organise des livraisons par la route, par la mer et, depuis peu, par drone pour les petits colis. Chaque moyen de transport a sa propre capacité, sa propre vitesse et son propre calcul de coût. Le service de planification doit fonctionner de la même façon quel que soit le moyen utilisé. Le patron **Factory Method** permet d'ajouter un nouveau moyen de transport sans toucher au planificateur.

Vous devez modéliser un système de planification de livraisons.

Le système contient :
- Une interface **Transport** avec :
    - une capacité maximale en kilogrammes (**obligatoire**) ;
    - une vitesse moyenne en km/h (**obligatoire**) ;
    - une opération `calculerCout(distance, poids)` (**obligatoire**) ;
    - une opération `estimerDuree(distance)` (**obligatoire**).
- Trois transports concrets :
    - **Camion** : capacité 10 000 kg, coût proportionnel à la distance et au poids.
    - **Bateau** : capacité 500 000 kg, coût fixe de départ plus un coût proportionnel au poids.
    - **Drone** : capacité 5 kg, coût fixe par livraison.
- Un créateur abstrait **Logistique** qui déclare `creerTransport()` et une opération `planifierLivraison(distance, poids)` qui renvoie un résumé (type de transport, coût, durée).
- **Contrainte** : si le poids dépasse la capacité du transport, `planifierLivraison` doit lever une exception explicite.
- **Optionnel** : une option « livraison express » qui majore le coût de 30 %.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Factory Method.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Planifiez une livraison avec chacun des trois créateurs et vérifiez le coût et la durée obtenus pour une distance et un poids donnés.
    - Vérifiez qu'une même distance donne des durées différentes selon le transport.
    - Cas limite : un poids exactement égal à la capacité maximale doit être accepté.
    - Cas limite : un poids supérieur à la capacité (par exemple 6 kg pour un drone) doit lever une exception.
    - Cas limite : une distance ou un poids nul ou négatif doit être refusé.
    - Vérifiez que l'option express majore bien le coût de 30 %.
    - Ajoutez un nouveau transport (par exemple **Train**) et vérifiez que le planificateur fonctionne sans aucune modification de son code.

## Exercice 3 — Export de rapports dans plusieurs formats (difficile)

**Contexte** : un logiciel de gestion de notes d'une école doit exporter les bulletins des élèves en **PDF**, en **CSV** et en **HTML**. Chaque format a ses propres règles (en-tête, séparateurs, balises). Le format choisi est lu dans un fichier de paramètres sous forme de texte. De nouveaux formats (par exemple **JSON**) seront ajoutés plus tard. Le patron **Factory Method** permet d'isoler la création de chaque exporteur.

Vous devez modéliser un système d'export de bulletins.

Le système contient :
- Une classe **Bulletin** avec le nom de l'élève, la classe, et une liste de matières avec leur note sur 20 (**obligatoire**).
- Une interface **Exporteur** avec :
    - une opération `exporter(bulletin)` qui renvoie le contenu sous forme de texte (**obligatoire**) ;
    - une extension de fichier (`.pdf`, `.csv`, `.html`) (**obligatoire**).
- Trois exporteurs concrets : **ExporteurPdf** (le contenu peut être simulé par du texte mis en forme), **ExporteurCsv**, **ExporteurHtml**.
- Un créateur abstrait **GenerateurRapport** qui déclare `creerExporteur()` et contient l'opération `genererRapport(bulletin)` qui :
    1. **valide** le bulletin ;
    2. crée l'exporteur ;
    3. exporte le bulletin ;
    4. renvoie le nom du fichier produit (nom de l'élève + extension) et son contenu.
- **Contrainte de validation** : un bulletin sans matière, une note hors de l'intervalle [0 ; 20] ou un nom d'élève vide doit être refusé avant toute création d'exporteur.
- **Contrainte d'extension** : il faut pouvoir obtenir le bon créateur à partir d'une chaîne lue dans les paramètres (`"pdf"`, `"csv"`, `"html"`), sans casse (`"PDF"` et `"pdf"` sont équivalents). Un format inconnu doit lever une exception explicite.
- **Contrainte de combinaison** : chaque exporteur ne doit être créé **qu'une seule fois** par créateur, même si `genererRapport` est appelée plusieurs fois (réutilisation de l'instance). Expliquez en quelques lignes en quoi cela rapproche votre solution d'un autre patron de création.

**Travail demandé :**
1. Réalisez le diagramme UML du patron Factory Method, en faisant apparaître la classe Bulletin et le mécanisme de choix du créateur.
2. Implémentez le patron en Kotlin.
3. Tests :
    - Générez un rapport dans chacun des trois formats pour un même bulletin et vérifiez l'extension et la présence du nom de l'élève et de chaque note dans le contenu.
    - Vérifiez que le CSV contient une ligne d'en-tête puis une ligne par matière.
    - Vérifiez que le HTML contient bien un tableau.
    - Vérifiez que `"Pdf"`, `"PDF"` et `"pdf"` donnent le même type de créateur.
    - Cas limite : un format inconnu (`"docx"`) doit lever une exception.
    - Cas limite : un bulletin sans matière, avec une note de `21` ou de `-1`, ou avec un nom vide doit être refusé, et aucun exporteur ne doit avoir été créé.
    - Appelez `genererRapport` plusieurs fois avec le même créateur et vérifiez que l'exporteur n'a été instancié qu'une fois.
    - Ajoutez un format **JSON** et vérifiez qu'aucune classe existante n'a dû être modifiée, à part le mécanisme de choix du créateur.