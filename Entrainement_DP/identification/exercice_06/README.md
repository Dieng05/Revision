# Exercice 06 — Import de relevés bancaires multi-formats (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

Le logiciel de comptabilité **ComptaFacile** importe les relevés bancaires de ses clients. Chaque banque envoie un **format différent** :

| Format | Exemple de ligne | Particularités |
|---|---|---|
| CSV (banque française) | `05/01/2026;Loyer;-850,00` | une ligne d'en-tête, virgule décimale |
| JSON lignes (néobanque) | `{"date":"2026-01-05","libelle":"Loyer","montant":-850.0}` | pas d'en-tête |
| Largeur fixe (UEMOA) | `20260105Salaire             000000655957` | en-tête **et** pied de page, montants en **FCFA** |

Quel que soit le format, l'import suit **toujours le même algorithme** :

1. découper le contenu en lignes et **retirer** l'en-tête et le pied de page éventuels ;
2. **analyser** chaque ligne pour en faire une `Operation` ;
3. **convertir** en EUR si nécessaire ;
4. **valider** : montant non nul, date qui n'est pas dans le futur ;
5. **détecter les doublons** déjà présents dans le registre ;
6. **enregistrer** ;
7. produire un **rapport** (importées, rejetées, doublons).

Le code de départ (`Importeurs.kt`) contient trois classes **indépendantes** qui recopient cet algorithme. En le recopiant, l'importeur JSON a **oublié** la détection des doublons et la vérification de la date future. Résultat : un client a vu son loyer comptabilisé **deux fois**.

## Nouvelles exigences

1. L'**ordre** des étapes est une exigence réglementaire : aucun format ne doit pouvoir le **changer** ni **sauter** la validation ou la détection des doublons.
2. Chaque format ne fournit **que ce qui lui est propre** : la façon de retirer l'en-tête, d'analyser une ligne, de convertir.
3. Certaines étapes sont **facultatives**, avec un comportement par défaut. Par exemple, la conversion ne fait rien par défaut.
4. Un nouveau format, **OFX** simplifié, doit pouvoir être ajouté en écrivant **uniquement** ce qui le distingue.
5. Le service Audit veut une étape facultative **« après enregistrement »**, appelée pour chaque opération enregistrée. Par défaut, elle ne fait rien.

## Pièges (lisez bien)

- On pourrait **injecter** des objets différents pour l'analyse, la conversion, etc. C'est défendable, mais l'énoncé insiste sur le fait que **l'ordre et les étapes obligatoires sont figés**, et que chaque format ne **redéfinit que quelques étapes**. Comparez les deux approches.
- Ce n'est pas un problème de **construction** d'objet étape par étape : on ne construit pas un objet complexe, on **exécute** un traitement.
- En Kotlin, les classes et méthodes sont `final` par défaut. Utilisez-le à votre avantage. Quelle méthode **ne doit surtout pas** être `open` ?

## Travail demandé

1. **Analyse** : listez les limites du code de départ. Faites un **tableau** qui indique, pour chaque étape de l'algorithme, comment chacun des trois importeurs la réalise. Repérez les écarts.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Écartez **deux** autres patrons, dont celui évoqué dans le premier piège. Votre argumentation doit faire au moins 4 lignes.
   - Expliquez la différence entre une **opération abstraite** (obligatoire) et un **crochet** (*hook*, facultatif), avec un exemple de chaque tiré de votre solution.
   - Expliquez le « **principe d'Hollywood** » et son lien avec ce patron.
3. **Conception**
   - **Diagramme de classes complet** : la classe abstraite avec la méthode qui fixe l'algorithme, les opérations abstraites, les crochets, les trois sous-classes concrètes, `Registre`, `Operation` et `RapportImport`. Indiquez clairement ce qui est `final`, `abstract` et `open`.
   - **Diagramme de séquence** : import d'un fichier à largeur fixe de 2 lignes, dont une en doublon. Montrez les allers-retours entre la méthode de la classe mère et les méthodes redéfinies dans la sous-classe.
4. **Implémentation en Kotlin**
   - La date du jour doit être **injectable**, pour pouvoir tester la vérification de date future.
   - Les montants : faut-il garder un `Double` ou passer à `BigDecimal` ? Justifiez votre choix. Vous pouvez faire évoluer `Operation`.
5. **Extension**
   - Ajoutez le format **OFX simplifié** : `<STMTTRN><DTPOSTED>20260105</DTPOSTED><NAME>Loyer</NAME><TRNAMT>-850.00</TRNAMT></STMTTRN>`, avec une transaction par ligne.
   - Ajoutez le crochet d'audit, et une sous-classe qui l'utilise.
6. **Synthèse** : avantages et inconvénients du patron. Parlez du couplage par héritage, de l'explosion de sous-classes si les variations se **croisent** (format × devise × règle de doublons…), et de la façon dont un autre patron répondrait à ce cas.

## Tests à écrire

- Adaptez les tests fournis. Les deux tests `BUG ACTUEL` doivent être **corrigés**.
- Vérifiez que les **quatre** formats rejettent une date future et un montant nul. Écrivez un test paramétré si possible.
- Vérifiez que les quatre formats détectent les doublons, **y compris entre deux formats différents**, par exemple la même opération importée en CSV puis en JSON.
- Testez les fichiers vides, et ceux qui ne contiennent qu'un en-tête ou un pied de page.
- Vérifiez que le crochet d'audit est appelé **exactement** une fois par opération enregistrée, et jamais pour un doublon.
- Prouvez par un test, ou par un argument de compilation, qu'une sous-classe **ne peut pas** redéfinir la méthode qui fixe l'ordre des étapes.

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
