# Méthode Abstract Factory — les étapes à suivre à l'examen

Phrase à retenir : **« Une fabrique = une famille complète. On change la fabrique, on change toute la famille. »**

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **les produits abstraits** : les types de composants qui forment une famille (Bouton, CaseACocher, ChampTexte…). → une interface chacun.

**Étape A2.** Repérer **les familles** (Clair, Sombre…). → une fabrique concrète chacune.

**Étape A3.** Faire un **tableau** au brouillon : lignes = familles, colonnes = produits. Chaque case = **une classe concrète** à écrire.

| | Bouton | CaseACocher | ChampTexte |
|---|---|---|---|
| Clair | BoutonClair | CaseACocherClaire | ChampTexteClair |
| Sombre | BoutonSombre | CaseACocherSombre | ChampTexteSombre |

**Étape A4.** Repérer **le client** (la Fenêtre) : il reçoit une fabrique et ne connaît **que les interfaces**.

**Étape A5.** Contraintes : « ne doit connaître aucune classe concrète » → le client ne manipule que la fabrique abstraite et les produits abstraits.

---

## PARTIE B — Diagramme de classe

**Étape B1.** En haut : l'interface **FabriqueX** `<<interface>>` avec **une méthode `creerProduit()` par colonne** du tableau.

**Étape B2.** Sous elle : **une fabrique concrète par ligne** (réalisation, pointillé).

**Étape B3.** À côté : **une interface par produit**, et sous chacune, **ses variantes** (une par famille).

**Étape B4.** Le **Client** : `Client --> FabriqueX` et `Client --> ProduitA`, `ProduitB`… (seulement les interfaces).

**Étape B5.** Les dépendances `<<create>>` : `FabriqueClaire ..> BoutonClair`, etc. (si le diagramme devient illisible, ne dessiner que pour une famille et l'écrire en note).

**Étape B6.** Note : « Changer de thème = changer la fabrique passée au client. »

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie : **Main/Test**, **fabrique concrète**, **Client** (Fenêtre), puis les **produits concrets**.

**Étape C2.** Main crée la fabrique (ex. FabriqueSombre).

**Étape C3.** Main crée le client en lui **passant la fabrique**.

**Étape C4.** Le client appelle successivement `creerBouton()`, `creerCase()`, `creerChamp()` sur la fabrique → à chaque fois `<<create>>` du produit sombre correspondant.

**Étape C5.** Client → chaque produit : `afficher()` → retours.

**Étape C6.** Note : « tous les produits viennent de la même famille ».

---

## PARTIE D — Développement

**Étape D1.** Les **interfaces produits** (une par colonne).

**Étape D2.** Les **produits concrets** (une par case du tableau). `afficher()` **renvoie** une chaîne qui contient le nom de la famille (ex. « Bouton sombre »).

**Étape D3.** L'**interface fabrique** : une méthode de création par produit, type de retour = **l'interface** produit.

**Étape D4.** Les **fabriques concrètes** : chaque méthode renvoie le produit de **sa** famille.

**Étape D5.** Le **client** : reçoit la fabrique dans son constructeur, crée ses composants avec elle, a une opération `afficher()` qui assemble les affichages.

**Étape D6.** Un `main` : la même Fenêtre avec deux fabriques différentes.

---

## PARTIE E — Tests unitaires

**Étape E1.** Recopier chaque ligne « Tests : » en nom de test.

**Étape E2.** Remplir dans cet ordre :
1. **Famille 1** : client créé avec la fabrique 1 → chaque composant est du bon type (`assertIs<BoutonClair>`) / l'affichage contient « clair ».
2. **Famille 2** : même chose avec la fabrique 2.
3. **Pas de mélange** : tous les composants d'un client appartiennent à la même famille.
4. **Changement de famille** : même code client, seule la fabrique change → résultat différent.

---

## EXEMPLE : exercice 1 (Thèmes)

**A1.** Produits → Bouton, CaseACocher, ChampTexte (chacun avec `afficher()`).
**A2.** Familles → Clair, Sombre.
**A3.** Tableau 2 × 3 → 6 classes concrètes.
**A4.** Client → **Fenetre**.
**A5.** Fenetre ne connaît que FabriqueTheme, Bouton, CaseACocher, ChampTexte.

**B.** FabriqueTheme (creerBouton, creerCaseACocher, creerChampTexte) ◁┈ FabriqueClaire, FabriqueSombre ; 3 interfaces produits, chacune ◁┈ 2 variantes ; Fenetre → FabriqueTheme et les 3 interfaces.

**C.** Main → create FabriqueSombre → create Fenetre(fabrique) → Fenetre → fabrique : creerBouton() → create BoutonSombre … ×3 → afficher() sur chacun.

**D.** 3 interfaces → 6 classes → FabriqueTheme → 2 fabriques → Fenetre(fabrique).

**E.**
1. Fenetre(FabriqueClaire) → 3 composants clairs ;
2. Fenetre(FabriqueSombre) → 3 composants sombres ;
3. même Fenetre, seule la fabrique change → affichage différent.

---

## Pièges à éviter
- Confondre avec Factory Method : ici **une interface avec plusieurs méthodes de création** (une famille), pas une seule méthode redéfinie par héritage.
- Fabrique qui renvoie le type concret au lieu de l'interface.
- Client qui fait `BoutonClair()` lui-même → la contrainte est violée.
- Oublier une case du tableau (une variante manquante).
