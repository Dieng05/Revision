# Exercice 01 — Moteur d'export de données sécurisé (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.
> C'est à vous de trouver le bon patron GoF, de le justifier et d'écarter les autres.

## Contexte

La société **DataFlux** exporte les données de ses clients (relevés, factures, journaux) vers des partenaires. Avant l'envoi, chaque export passe par une suite de **transformations** :

| Transformation | Effet | Inverse |
|---|---|---|
| Compression | RLE : `aaabcc` → `3a1b2c` | décompression |
| Chiffrement | César : les minuscules sont décalées de *n* | déchiffrement |
| Encodage | Base64 | décodage |

Chaque client choisit les transformations qu'il veut **et leur ordre**. Les combinaisons sont lues dans le contrat du client au moment de l'exécution. Par exemple :

- **Client Standard** : compression → chiffrement → Base64.
- **BanqueAtlantique** : compression → Base64 → chiffrement.
- **OrangeLogistique** : chiffrement seul, avec un décalage de 7.
- **AuditPublic** : aucune transformation.

Toute donnée exportée doit pouvoir être **ré-importée**. L'import applique les transformations inverses, **dans l'ordre inverse**.

Le code de départ se trouve dans `src/main/kotlin/.../ServiceExport.kt`. On y trouve deux approches :

1. Un `ServiceExport` qui prend une liste de booléens et un drapeau `ordreInverse`, ajouté en urgence pour BanqueAtlantique.
2. Une hiérarchie de sous-classes (`ExportCompresseChiffre`, `ExportCompresseChiffreBase64`…), encore utilisée par l'application mobile.

## Nouvelles exigences

- **Signature** : nouvelle transformation qui ajoute `#<somme de contrôle>` à la fin du texte. L'inverse vérifie la somme et la retire, ou lève une exception si elle est fausse.
- **Majuscules** : un partenaire veut tout recevoir en majuscules. Cette transformation n'est **pas réversible**. Que doit faire l'import ?
- On doit pouvoir ajouter une transformation **sans modifier** les classes existantes.
- Une même transformation peut apparaître **deux fois** dans une chaîne, par exemple chiffrement(3) → Base64 → chiffrement(5).
- La composition doit pouvoir être **construite dynamiquement** à partir d'une liste de codes lue dans le contrat : `["RLE", "CESAR:3", "B64"]`.

## Pièges (lisez bien)

- Les transformations s'appliquent « l'une après l'autre ». Ce n'est **pas** pour autant une affaire de choix d'un seul destinataire qui traite la requête : **toutes** les transformations s'appliquent.
- On pourrait penser à « changer d'algorithme à la volée ». Mais ici, on **cumule** des comportements, on ne choisit pas *un* algorithme parmi plusieurs.
- La compression RLE et le chiffrement de César **commutent**, c'est-à-dire que l'ordre entre ces deux-là ne change rien. Base64, lui, ne commute avec aucun des deux. Vos tests doivent le montrer.

## Travail demandé

1. **Analyse du code de départ**
   - Listez au moins **cinq** limites : explosion combinatoire, principe ouvert/fermé, duplication, cohérence entre export et import, testabilité…
   - Combien de sous-classes faudrait-il pour couvrir **toutes** les combinaisons ordonnées de 5 transformations sans répétition ? Faites le calcul.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez **la phrase de l'énoncé** qui vous a mis sur la piste.
   - Citez **deux** autres patrons qui pourraient sembler convenir, et expliquez en 2 lignes chacun pourquoi vous les écartez.
   - Nommez les participants du patron et associez chacun à une classe de votre solution.
3. **Conception, avant tout code**
   - **Diagramme de classes UML complet** : interface, classes concrètes, attributs, méthodes, relations et multiplicités. Montrez bien la relation qui fait la force du patron.
   - **Diagramme de séquence** : export puis import d'un texte pour BanqueAtlantique (compression → Base64 → chiffrement). On doit voir l'imbrication des appels **et** l'ordre inverse à l'import.
4. **Implémentation en Kotlin**, dans `src/main/kotlin/com/revision/identification/exercice01/`
   - Supprimez les booléens et la hiérarchie de sous-classes.
   - Écrivez une fonction `construireDepuisContrat(codes: List<String>)` qui assemble la chaîne. Un code inconnu lève une exception explicite.
   - Les opérations **renvoient** des valeurs : pas de `println`.
5. **Extension** : ajoutez Signature et Majuscules **sans modifier** les classes existantes. Expliquez votre choix pour l'inverse de Majuscules.
6. **Synthèse** : en 5 lignes, quelle est la différence d'**intention** entre votre patron et le patron *Proxy* ? Leur diagramme de classes se ressemble beaucoup.

## Tests à écrire

Les tests de départ dans `src/test/kotlin` figent le comportement actuel. Adaptez-les à votre nouvelle API : **les résultats attendus ne doivent pas changer**. Ajoutez ensuite des tests qui vérifient :

- chaque transformation seule, et son inverse ;
- l'aller-retour (export puis import) pour **les quatre clients** du contexte ;
- que compression et chiffrement commutent, mais pas Base64 et chiffrement ;
- une chaîne contenant **deux fois** la même transformation ;
- qu'une signature corrompue lève une exception ;
- les cas limites : texte vide, chaîne sans aucune transformation, code inconnu dans le contrat (`"ZIP"`) ;
- **l'extension** : un test qui utilise Signature, écrit **sans modifier** les fichiers existants.

## Lancer le projet

```bash
mvn test
```

## Barème indicatif (sur 20)

| Partie | Points |
|---|---|
| Analyse + identification + justification (pourquoi pas les autres) | 4 |
| Diagramme de classes | 4 |
| Diagramme de séquence | 2 |
| Code Kotlin | 6 |
| Tests (dont cas limites et extension) | 4 |
