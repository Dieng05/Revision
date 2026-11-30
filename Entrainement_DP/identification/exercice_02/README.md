# Exercice 02 — Circuit d'approbation des notes de frais (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

Le groupe **SahelConseil** (siège à Paris, filiales à Dakar et à Abidjan) traite chaque mois plusieurs milliers de **notes de frais**. Chaque note passe par un circuit d'approbation :

1. **Conformité** : refus si le montant est ≤ 0, si la catégorie est `ALCOOL`, ou s'il manque le justificatif d'une note de plus de 25 €.
2. **Manager** : approuve jusqu'à 100 € (200 € à Dakar).
3. **Directeur** : approuve jusqu'à 1 000 €, **sauf** le matériel de plus de 500 €, qu'il doit transmettre.
4. **DAF** : approuve jusqu'à 10 000 €, **sauf** les voyages internationaux. La filiale de Dakar **n'a pas de DAF**.
5. **PDG** : dernier recours. Il refuse au-delà de 50 000 €.

Un approbateur **absent** transmet automatiquement la note au niveau suivant. Chaque étape écrit une ligne dans un **journal** d'audit.

Le code de départ (`ServiceApprobation.kt`) contient tout le circuit dans une seule méthode de 60 lignes. La filiale de Dakar a **copié-collé** cette méthode et l'a « adaptée » : en le faisant, elle a **perdu** la règle sur le matériel.

## Nouvelles exigences

- La filiale d'**Abidjan** ajoute un niveau **« Contrôleur de gestion »** entre le Directeur et le DAF. Il approuve le matériel jusqu'à 3 000 €.
- Le **circuit** de chaque filiale (quels niveaux, dans quel ordre, avec quels seuils) doit pouvoir être **assemblé au démarrage** à partir d'une configuration, sans aucune duplication de code.
- On doit pouvoir ajouter un niveau d'approbation **sans modifier** les niveaux existants ni le code client qui soumet la note.
- Le code client (`PortailEmploye`) envoie la note **sans savoir** qui va la traiter.
- La gestion des absences doit être **écrite une seule fois**, et non dans chaque niveau.

## Pièges (lisez bien)

- Une note de frais a un « statut » qui évolue. Mais ici, la note ne change **pas** de comportement selon son statut : on cherche **qui** va la traiter.
- Les seuils changent selon la filiale. Changer **un** seuil n'est pas le problème de fond. Le problème, c'est l'**enchaînement variable** des intervenants.
- Chaque niveau a deux possibilités : **décider** (approuver ou refuser) ou **transmettre**. Une note ne doit **jamais** être décidée deux fois.

## Travail demandé

1. **Analyse** : listez les limites du code de départ. Identifiez au moins **un bug** causé par la duplication (comparez les versions Paris et Dakar).
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase de l'énoncé décisive.
   - Citez **deux** patrons qui pourraient sembler convenir, et écartez-les en 2 lignes chacun.
   - Où placez-vous la gestion des **absences** et du **journal** pour ne les écrire qu'une fois ? Quel patron de comportement complémentaire pourriez-vous utiliser pour cela ? Il n'est pas obligatoire, mais justifiez votre choix.
3. **Conception**
   - **Diagramme de classes complet** : la classe abstraite ou l'interface, les niveaux concrets, la référence vers le suivant, `NoteDeFrais`, `Decision` et la classe qui assemble le circuit.
   - **Diagramme de séquence** : une note `MATERIEL` de 700 € au siège, **avec le Directeur absent**. Montrez chaque transmission et le moment où la décision est prise.
4. **Implémentation en Kotlin**
   - Un `CircuitFactory` (ou équivalent) construit les circuits **Paris**, **Dakar** et **Abidjan**.
   - Supprimez `ServiceApprobationDakar`.
   - Que se passe-t-il si **aucun** niveau ne décide, c'est-à-dire si la note arrive en bout de chaîne ? Gérez ce cas proprement.
5. **Extension** : ajoutez le niveau « Contrôleur de gestion » pour Abidjan, **sans modifier** aucune classe de niveau existante.
6. **Synthèse** : avantages et inconvénients du patron. Pensez à la garantie de traitement, au débogage et aux performances sur une longue chaîne.

## Tests à écrire

- Adaptez les tests de caractérisation fournis : les décisions attendues ne changent pas.
- Testez chaque **seuil exact**, par exemple 100 € et 100,01 €.
- Testez la règle « matériel > 500 € » **dans les trois filiales**, ce qui prouve que le bug de Dakar est corrigé.
- Testez des absences **multiples**, par exemple Manager et Directeur absents en même temps.
- Testez l'absence du PDG, en bout de chaîne.
- Vérifiez le contenu **et l'ordre** du journal d'audit.
- Testez que le circuit de Dakar ne contient **pas** de DAF.
- **Extension Abidjan** : du matériel de 2 500 € est approuvé par le Contrôleur de gestion.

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
