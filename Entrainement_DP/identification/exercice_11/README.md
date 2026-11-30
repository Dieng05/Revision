# Exercice 11 — Souscription de contrats d'assurance auto (difficile)

> **Patron à trouver.** Le nom du patron n'est pas donné, et l'énoncé contient des **pièges**.

## Contexte

L'assureur **TerangaAssur** vend des contrats d'assurance auto. Un contrat comporte : un titulaire, sa date de naissance, un véhicule, une formule (`TIERS`, `INTERMEDIAIRE`, `TOUS_RISQUES`), une franchise, des options (bris de glace, assistance, vol), un éventuel conducteur secondaire et un coefficient bonus-malus.

Le code de départ (`Contrats.kt`) crée un contrat avec un **constructeur de 11 paramètres**, dont trois booléens à la suite. Dans `FabriqueContrats`, l'offre « jeune conducteur » a **inversé** deux booléens : les clients reçoivent le bris de glace au lieu de l'assistance. Toutes les propriétés sont en `var`, et rien n'empêche de créer un contrat **incohérent** (vol en formule tiers, franchise négative…).

La souscription en ligne se fait en **quatre écrans** successifs : conducteur, véhicule, formule, options. Le contrat n'est **valide** qu'à la fin.

## Règles métier

- Le **vol** est interdit en formule `TIERS`.
- La franchise est comprise entre 150 € et 1 500 €. En `TOUS_RISQUES`, elle est au plus de 500 €.
- Le conducteur secondaire doit avoir **au moins 18 ans**.
- Le bonus-malus est compris entre 0,50 et 3,50.

## Nouvelles exigences

1. Le contrat final doit être **immuable**, et il doit être **impossible** d'obtenir un contrat qui viole une règle.
2. La construction doit pouvoir se faire **étape par étape**, au fil des quatre écrans, avec un objet intermédiaire qui peut rester incomplet.
3. Les offres commerciales (« jeune conducteur », « sérénité »…) décrivent une **suite d'étapes** réutilisable. Une nouvelle offre ne doit modifier ni le contrat, ni les offres existantes.
4. À partir des **mêmes étapes**, on doit pouvoir produire **deux résultats** différents : l'objet `ContratAuto`, **et** le document texte des « conditions particulières ». Aujourd'hui ce texte est recalculé à part.
5. Plus aucune suite de booléens positionnels.

## Pièges (lisez bien)

- Kotlin a des **paramètres nommés** et des **valeurs par défaut**. Ils règlent le problème des booléens inversés. Expliquez pourquoi ils ne répondent **pas** aux exigences 2, 3 et 4.
- Il ne s'agit pas de créer des **familles** d'objets apparentés (un contrat auto + un contrat habitation d'une même gamme). On construit **un seul** objet complexe.
- On pourrait copier un contrat « modèle » puis le modifier. Pourquoi est-ce moins sûr ici, alors que le patron correspondant existe ?

## Travail demandé

1. **Analyse** : listez au moins **cinq** limites du code de départ.
2. **Identification**
   - Quel patron GoF utilisez-vous ? Citez la phrase décisive.
   - Écartez **deux** autres patrons, dont celui du deuxième piège.
   - Nommez les participants (monteur, monteur concret, directeur, produit) et associez-les à vos classes. Le directeur est-il obligatoire ?
3. **Conception**
   - **Diagramme de classes** complet, avec **deux** monteurs concrets (contrat et conditions particulières).
   - **Diagramme de séquence** : le directeur construit l'offre « jeune conducteur » avec chacun des deux monteurs.
4. **Implémentation en Kotlin**
   - Le constructeur de `ContratAuto` n'est plus accessible directement.
   - Les règles sont vérifiées **une seule fois**, au moment de `construire()`, avec un message clair qui liste **toutes** les erreurs.
   - Comparez votre solution avec un DSL Kotlin (`contrat { formule(...); option(...) }`).
5. **Extension** : ajoutez l'offre « Étudiant » (tiers, franchise 800 €, assistance) sans modifier les classes existantes.
6. **Synthèse** : en 5 lignes, quand un simple `data class` avec `copy()` et `require()` suffit-il ?

## Tests à écrire

- Adaptez les tests fournis. Les tests `BUG ACTUEL` et `DEFAUT ACTUEL` doivent être **inversés**.
- Chaque règle métier violée → exception, avec un message qui la nomme.
- Plusieurs règles violées en même temps → **toutes** apparaissent dans le message.
- Construction en quatre étapes, avec un monteur incomplet qui refuse de construire.
- Le directeur produit un contrat **et** des conditions particulières cohérents entre eux.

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
