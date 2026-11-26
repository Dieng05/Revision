# Exercice 01 — Plateforme de documents administratifs multi-pays (difficile)

> **Patron à trouver.** L'énoncé ne donne pas son nom, et il contient des **pièges**.
> C'est à vous d'identifier le patron de **création** adapté et de justifier votre choix.

## Contexte

La société **AdminEasy** vend un logiciel qui produit les documents administratifs des petites entreprises. Le logiciel est aujourd'hui utilisé au **Sénégal**, en **France** et au **Canada (Québec)**. Il doit ouvrir en **Belgique** l'an prochain.

Pour chaque client, le logiciel produit **trois documents** :

- une **Facture** : un numéro, un montant HT, et une opération `montantTTC()` qui applique la TVA du pays (Sénégal 18 %, France 20 %, Québec 14,975 %) ;
- un **BonDeLivraison** : il reprend le numéro de la facture et affiche l'adresse de livraison au format du pays (le Québec met le code postal **après** la province, la France met le code postal **avant** la ville, etc.) ;
- une **MentionLegale** : un texte qui cite la loi applicable au pays (par exemple « Code général des impôts – Sénégal »).

Un incident a eu lieu le mois dernier : un client français a reçu une facture calculée avec la TVA française, mais avec une mention légale **sénégalaise** et un bon de livraison au format **québécois**. Le service juridique exige que ce problème **ne puisse plus se reproduire par construction** : il doit être impossible, pour le code qui produit les documents, d'obtenir des documents de pays différents pour un même client.

Le pays est lu au démarrage dans un fichier de configuration sous forme de texte (`"SN"`, `"FR"`, `"QC"`).

Le module **GenerateurDossier** est la classe qui assemble le dossier complet d'un client (les trois documents). Il est maintenu par une autre équipe. **Il ne doit contenir aucun `if`, aucun `when` et aucune référence à un pays ou à une classe concrète de document.** Quand la Belgique arrivera, l'équipe ne veut **pas modifier** `GenerateurDossier`.

## Pièges volontaires (lisez bien)

- Une facture a plusieurs champs. **Ce n'est pas** un problème de construction étape par étape : tous les champs sont obligatoires et connus dès le départ.
- On parle de dupliquer un dossier pour un nouveau client dans le cahier des charges futur. **Ce n'est pas** demandé ici.
- Le pays vient d'un fichier texte. Il faudra bien transformer ce texte en objet **à un seul endroit** du programme (et cet endroit n'est pas `GenerateurDossier`).

## Travail demandé

1. **Identification**
   - Quel patron de création utilisez-vous ? Citez la phrase de l'énoncé qui vous a mis sur la piste.
   - Expliquez en 3 lignes pourquoi **Factory Method** seul ne suffit pas ici.
   - Expliquez en 2 lignes pourquoi **Builder** n'est pas le bon choix.
   - Nommez les participants du patron et associez chaque participant à une classe de l'énoncé.
2. **Diagramme de classes UML** du patron (avec la note qui explique la règle de cohérence).
3. **Diagramme de séquence** : `GenerateurDossier` produit le dossier complet d'un client français.
4. **Implémentation en Kotlin** dans `src/main/kotlin/com/revision/creation/exercice01/`.
   - Les opérations **renvoient** des valeurs (texte, montants) : pas seulement des `println`.
   - Une fonction (hors de `GenerateurDossier`) transforme le code pays `"SN" / "FR" / "QC"` en l'objet adapté. Un code inconnu lève une exception explicite.
5. **Tests** dans `src/test/kotlin/com/revision/creation/exercice01/` :
   - Pour chacun des trois pays, vérifiez que `montantTTC()` donne la bonne valeur pour 1000 HT (1180 / 1200 / 1149,75).
   - Vérifiez que, pour un même dossier, les **trois documents appartiennent au même pays** (aucun mélange possible).
   - Vérifiez que le bon de livraison reprend bien le **numéro de la facture**.
   - Vérifiez le format d'adresse : code postal avant la ville en France, après la province au Québec.
   - Cas limite : un code pays inconnu (`"XX"`, `""`, `"fr"` en minuscules — à vous de décider et de justifier) lève une exception ou est accepté.
   - Cas limite : un montant HT négatif est refusé.
   - **Extension** : ajoutez la Belgique (TVA 21 %, mention « Code de la TVA – Belgique ») et montrez par un test que `GenerateurDossier` fonctionne **sans aucune modification de son code**.

## Barème indicatif (sur 20)

| Partie | Points |
|---|---|
| Identification + justification (pourquoi pas les autres) | 4 |
| Diagramme de classes | 4 |
| Diagramme de séquence | 2 |
| Code Kotlin | 6 |
| Tests (dont cas limites et extension Belgique) | 4 |
