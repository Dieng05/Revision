# Exercice 05 — Rapports financiers sur un entrepôt de données distant (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

La société **BaobabRetail** génère des **rapports financiers** par année et par région à partir d'un entrepôt de données dans le cloud. Cet entrepôt pose trois problèmes :

- il est **lent** : ouvrir une connexion prend plusieurs secondes ;
- il est **facturé à la requête** : chaque requête coûte de l'argent ;
- il contient des **données sensibles** : seuls les rôles `FINANCE` et `DIRECTION` y ont accès, et le rapport `SIEGE` est réservé à la `DIRECTION`.

Le code de départ (`ServiceRapports.kt`) mélange **dans une seule méthode** quatre responsabilités : le contrôle d'accès, le cache, la journalisation et le **vrai** travail métier, c'est-à-dire la requête. En plus, la connexion est ouverte **dès la création** du service, même pour un utilisateur qui n'aura jamais le droit de générer un rapport.

## Nouvelles exigences

1. Le **contrôleur web** (`ControleurRapports`) ne doit **pas savoir** s'il parle au vrai service ou à un intermédiaire. Il continue d'appeler `genererRapport(annee, region)` exactement comme avant.
2. La connexion à l'entrepôt ne doit être ouverte qu'au **premier** rapport réellement demandé, et jamais pour un utilisateur refusé.
3. Les rapports de l'**année en cours** ne doivent **jamais** être mis en cache. Leurs données changent tous les jours.
4. On doit pouvoir **désactiver** le cache en test, ou le contrôle d'accès dans un outil d'administration, **sans modifier** le service métier.
5. L'équipe sécurité veut écrire **ses** règles d'accès dans **sa** classe à elle, sans toucher au code de l'équipe *data*.
6. Le service métier réel doit pouvoir être testé **seul**, sans sécurité ni cache.

## Pièges (lisez bien)

- La structure de la solution ressemble **beaucoup** à celle du patron de l'exercice 01 : un objet qui a la même interface qu'un autre et qui lui délègue le travail. **L'intention est différente.** Votre justification doit expliquer cette différence précisément.
- Il ne s'agit pas de **simplifier** l'accès à un sous-système complexe : l'interface reste **exactement** la même.
- Vous aurez sans doute **plusieurs** intermédiaires (sécurité, cache, chargement différé). Dans quel **ordre** les empiler ? Mettre la sécurité **après** le cache crée une faille : laquelle ?

## Travail demandé

1. **Analyse** : listez les limites du code de départ et rattachez chacune à un principe SOLID.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Ce patron a plusieurs **variantes** classiques : virtuel, protection, cache, distant, journalisation… Lesquelles apparaissent ici ?
   - Écartez **deux** autres patrons, avec 2 lignes chacun. L'un des deux doit être celui de l'exercice 01.
3. **Conception**
   - **Diagramme de classes complet** : l'interface commune, le service réel, chaque intermédiaire, la connexion, l'utilisateur et le client.
   - **Diagramme de séquence** : l'utilisateur `moussa` (FINANCE) demande deux fois `2025 / NORD`, puis `2025 / SIEGE`. Montrez l'ouverture différée de la connexion, l'utilisation du cache au deuxième appel, puis le refus.
4. **Implémentation en Kotlin**
   - L'année en cours doit être **injectée**, avec un `Clock` ou un paramètre, pour que ce soit testable.
   - Écrivez une fonction d'assemblage qui construit la pile d'intermédiaires dans le **bon** ordre.
5. **Extension** : ajoutez un intermédiaire **Quota** qui refuse au-delà de 5 requêtes réelles vers l'entrepôt par utilisateur et par jour. Les rapports servis depuis le cache **ne comptent pas**. Où le placez-vous dans la pile ?
6. **Synthèse** : dans un tableau, comparez votre patron au patron de l'exercice 01 : intention, qui crée l'objet réel, connaissance de l'objet réel, empilement typique.

## Tests à écrire

- Adaptez les tests fournis. Le test `DEFAUT ACTUEL` doit être **inversé** : 0 connexion ouverte.
- Testez le service réel **seul**.
- Testez le cache seul, avec un faux service qui compte les appels.
- Vérifiez que l'année en cours n'est **jamais** mise en cache. Testez avec une horloge figée.
- Testez la sécurité : les trois rôles, et le cas du `SIEGE`.
- **Test de la faille** : montrez qu'avec un mauvais ordre (cache avant sécurité), un stagiaire obtient un rapport déjà en cache. Montrez ensuite que votre ordre l'en empêche.
- Testez que le journal contient bien les lignes `REFUS`, `CACHE` et `OK`, dans l'ordre.
- **Extension** : le quota bloque à la 6ᵉ requête réelle, mais pas pour un rapport servi depuis le cache.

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
