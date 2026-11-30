# Exercice 03 — Supervision de la chaîne du froid (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

L'entrepôt pharmaceutique **PharmaNord** stocke des vaccins entre **2 °C et 8 °C**. Des **capteurs** (température, humidité) envoient une mesure toutes les 30 secondes. Aujourd'hui, à chaque mesure, un capteur :

- met à jour le **tableau de bord** ;
- envoie un **SMS** d'astreinte si la valeur sort de la plage autorisée ;
- écrit une ligne dans le **journal** réglementaire.

Le code de départ (`Entrepot.kt`) montre que chaque capteur **connaît** chacun de ces services, puisqu'il les reçoit dans son constructeur et les appelle directement. Un incident a eu lieu : la passerelle SMS est tombée en panne, la mesure n'a **pas été journalisée**, et l'entrepôt a reçu une **amende** pour trou dans le journal réglementaire.

## Nouvelles exigences

1. Le service **Assurance** veut être prévenu **uniquement** des températures supérieures à 12 °C, avec la zone et l'heure.
2. Le service **Qualité** veut un SMS dès que l'humidité dépasse 70 %.
3. Un module **Statistiques** calcule la moyenne glissante des 10 dernières mesures de chaque capteur.
4. Les services doivent pouvoir **s'abonner et se désabonner pendant l'exécution**. Par exemple, l'astreinte SMS n'est active que la nuit.
5. Ajouter un service ne doit **jamais** modifier les classes de capteurs.
6. La panne d'un service ne doit **jamais** empêcher les autres d'être prévenus. Le journal doit **toujours** être écrit.
7. Un même service, comme le Journal, peut écouter **plusieurs capteurs de types différents**.

## Pièges (lisez bien)

- On pourrait vouloir une classe centrale qui fasse communiquer tout le monde. Mais ici, les services ne se parlent **pas entre eux** : seule la relation « une source, plusieurs intéressés » compte.
- Ce n'est pas une chaîne où **un seul** service traiterait la mesure : **tous** les abonnés doivent la recevoir.
- Faut-il envoyer la valeur aux abonnés (*push*), ou les laisser venir la lire sur le capteur (*pull*) ? Il n'y a pas de réponse unique : choisissez et justifiez.

## Travail demandé

1. **Analyse** : listez les limites du code de départ. Expliquez **précisément** la cause technique de l'incident de l'amende.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Écartez **deux** autres patrons qui pourraient sembler convenir.
   - Les capteurs de température et d'humidité partagent la gestion des abonnements. Comment évitez-vous de la dupliquer ?
3. **Conception**
   - **Diagramme de classes complet** : le sujet observé (abstrait ou interface), les capteurs concrets, l'interface des abonnés, les cinq services, l'objet *Mesure* ou *Événement* si vous en créez un, et les multiplicités.
   - **Diagramme de séquence** : le capteur Z1 mesure 13 °C la nuit. Le tableau de bord, le SMS (**en panne**), le journal et l'assurance sont abonnés. Montrez le parcours de la liste, l'exception capturée, et le fait que le journal est quand même notifié.
4. **Implémentation en Kotlin**
   - Le **filtrage** (seuil de 12 °C, plage 2–8 °C, 70 %) est-il fait par le capteur ou par l'abonné ? Justifiez votre choix.
   - L'abonnement et le désabonnement doivent être possibles **pendant** une notification, sans `ConcurrentModificationException`.
5. **Extension** : ajoutez les services Assurance et Statistiques **sans toucher** aux capteurs.
6. **Synthèse** : risques du patron (fuites mémoire si on oublie de se désabonner, ordre de notification, cascades de notifications) et comment vous les traitez.

## Tests à écrire

- Adaptez les tests fournis. Le dernier, `DEFAUT ACTUEL`, doit être **inversé** : le journal est écrit **malgré** la panne SMS.
- Un abonné désabonné ne reçoit plus rien.
- Un abonné qui se désabonne **pendant** une notification ne provoque pas de plantage.
- L'assurance ne reçoit **que** les mesures supérieures à 12 °C. Testez avec 12,0 et 12,1.
- La moyenne glissante est correcte avec moins de 10 mesures, avec exactement 10, puis avec 11.
- Le Journal abonné à deux capteurs de types différents reçoit les deux flux.
- Une mesure **sans aucun** abonné ne plante pas.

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
