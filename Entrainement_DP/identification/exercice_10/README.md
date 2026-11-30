# Exercice 10 — Éditeur de texte avec annulation (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

La start-up **NotaBene** développe un éditeur de texte léger. L'utilisateur peut écrire, effacer, tout passer en majuscules, remplacer un mot par un autre, compter les mots. Ces actions sont déclenchées depuis **trois** endroits : la barre d'outils, les raccourcis clavier et, bientôt, un **assistant vocal**.

Le code de départ (`Editeur.kt`) présente plusieurs problèmes :

- chaque action est identifiée par une **chaîne de caractères** recopiée dans chaque déclencheur. Une faute de frappe (`"MAJUSCULE"`) fait planter le raccourci **à l'exécution** ;
- l'annulation sauvegarde une **copie complète** du texte avant chaque action. Sur un document de 10 Mo avec 50 niveaux d'annulation, l'éditeur consomme 500 Mo ;
- une action qui ne modifie rien (`COMPTER`) consomme quand même un niveau d'annulation ;
- il n'y a **pas de rétablissement** (*redo*).

## Nouvelles exigences

1. **Annuler** et **rétablir** sur 50 niveaux, sans copier tout le texte à chaque action.
2. **Macros** : l'utilisateur enregistre une suite d'actions, lui donne un nom, puis la rejoue. Une macro rejouée s'annule en **un seul** ctrl+Z.
3. **Journal de session** : toutes les actions sont enregistrées pour être **rejouées** sur un autre poste (reprise après plantage).
4. **Assistant vocal** : « mets tout en majuscules » déclenche la **même** action que le bouton, sans dupliquer de code.
5. Les déclencheurs (barre, clavier, voix) ne doivent **pas connaître** le `Document` ni la façon dont l'action s'exécute.
6. Ajouter une action (par exemple « Inverser la casse ») ne doit modifier **ni** l'éditeur, **ni** les déclencheurs existants.

## Pièges (lisez bien)

- Sauvegarder l'état complet de l'objet avant une action, c'est ce que fait déjà le code de départ, et cela correspond à un autre patron GoF. Il n'est pas « faux », mais il ne répond **ni** aux macros, **ni** au journal rejouable, **ni** au découplage des déclencheurs. Les deux peuvent même se **combiner** : où cela aurait-il du sens ici ?
- On ne cherche pas à choisir **un algorithme** parmi plusieurs pour **une même** tâche. On cherche à **transformer une demande en objet**, qu'on peut stocker, rejouer et défaire.
- Pour « Remplacer » et « Majuscules », défaire l'action n'est pas trivial. Que doit mémoriser l'objet pour pouvoir s'annuler ?

## Travail demandé

1. **Analyse** : listez au moins **cinq** limites du code de départ. Calculez la mémoire consommée par l'historique actuel pour un document de 10 Mo et 50 niveaux.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Écartez **deux** autres patrons, dont celui du premier piège.
   - Nommez les participants (commande, commande concrète, invocateur, récepteur, client) et associez-les à vos classes.
3. **Conception**
   - **Diagramme de classes** complet, avec la macro et l'historique à deux piles.
   - **Diagramme de séquence** : écrire « abc » → majuscules → annuler → rétablir.
4. **Implémentation en Kotlin**
   - Plus aucune chaîne de caractères pour identifier une action.
   - Une nouvelle action annule la pile de rétablissement. Justifiez.
   - Les actions qui ne modifient rien ne vont pas dans l'historique.
5. **Extension** : ajoutez « Inverser la casse », les macros et l'assistant vocal (simulé : une `Map<String, …>` de phrases).
6. **Synthèse** : en 5 lignes, comment votre solution permettrait-elle une **file d'attente** d'actions exécutées plus tard (édition hors ligne synchronisée) ?

## Tests à écrire

- Adaptez les tests fournis. Les tests `BUG ACTUEL` et `DEFAUT ACTUEL` doivent être **inversés**.
- Chaque action : exécuter, annuler, rétablir.
- Annuler 3 fois puis rétablir 2 fois ; puis une nouvelle action vide la pile de rétablissement.
- Limite de 50 niveaux : la 51ᵉ annulation ne fait rien.
- Macro de 3 actions annulée en un seul appel.
- Journal : rejouer la session sur un éditeur vierge donne exactement le même texte.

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
