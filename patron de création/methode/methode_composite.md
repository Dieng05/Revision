# Méthode Composite — les étapes à suivre à l'examen

Phrase à retenir : **« La feuille répond, le composite demande à ses enfants et additionne. »**

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **le Composant** : l'interface commune (ElementSysteme…) avec les opérations qui s'appliquent à tout l'arbre (taille, afficher, prix…).

**Étape A2.** Repérer **la Feuille** : l'élément simple, sans enfants, qui a une valeur fixe (Fichier).

**Étape A3.** Repérer **le Composite** : le conteneur, avec une **liste d'enfants de type Composant** (Dossier).

**Étape A4.** Pour chaque opération, écrire au brouillon :
- dans la feuille → **valeur directe** ;
- dans le composite → **combinaison des enfants** (somme, max, concaténation…).

**Étape A5.** Contraintes : composite vide → valeur neutre (0, chaîne vide) ; « afficher avec indentation » → on passe l'indentation **+1** aux enfants ; ajouter / retirer → seulement dans le composite.

---

## PARTIE B — Diagramme de classe

**Étape B1.** L'interface **Composant** `<<interface>>` : attributs communs (nom) + opérations communes.

**Étape B2.** La **Feuille** (réalisation) : son attribut propre (taille fixe), redéfinit les opérations.

**Étape B3.** Le **Composite** (réalisation) :
- `- enfants : List<Composant>` ;
- `+ ajouter(e : Composant)`, `+ retirer(e : Composant)` ;
- redéfinit les opérations.

**Étape B4.** **La relation clé** : `Composite o-- "0..*" Composant : enfants` (agrégation du composite **vers l'interface**, pas vers la feuille). C'est la boucle qui dessine l'arbre.

**Étape B5.** `Client --> Composant`.

**Étape B6.** Note sur l'opération du composite : « somme de taille() des enfants ».

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie : **Client**, **dossier racine**, **fichier 1**, **sous-dossier**, **fichier 2**.

**Étape C2.** Client → racine : `taille()`.

**Étape C3.** Racine → fichier 1 : `taille()` → 10.

**Étape C4.** Racine → sous-dossier : `taille()` → sous-dossier → fichier 2 : `taille()` → 20 → retour 20.

**Étape C5.** Racine additionne → retour 30 au client. Mettre la boucle dans un cadre `loop` « pour chaque enfant ».

---

## PARTIE D — Développement

**Étape D1.** L'**interface Composant** (avec `val nom`).

**Étape D2.** La **Feuille** : constructeur (nom, valeur), opérations directes. `afficher(indentation)` **renvoie** une chaîne (pas seulement `println`) : espaces × indentation + nom + taille.

**Étape D3.** Le **Composite** :
- liste mutable privée d'enfants ;
- `ajouter` / `retirer` ;
- `taille()` = somme des `taille()` des enfants (liste vide → 0 tout seul) ;
- `afficher(indentation)` = sa ligne + `afficher(indentation + 1)` de chaque enfant.

**Étape D4.** (Si l'énoncé le demande) interdire d'ajouter un composite dans lui-même / dans ses descendants → exception.

**Étape D5.** Un `main` : construire l'arbre de l'énoncé et afficher.

---

## PARTIE E — Tests unitaires

**Étape E1.** Recopier chaque ligne « Tests : » en nom de test. Construire **l'arbre de l'énoncé** dans une fonction utilitaire (ou `@BeforeEach`).

**Étape E2.** Remplir dans cet ordre :
1. **Calcul total** sur l'arbre de l'énoncé (calculer le résultat à la main avant !).
2. **Uniformité** : une variable de type Composant qui contient une feuille, une autre un composite → même appel `taille()`.
3. **Affichage** : comparer avec la chaîne attendue (lignes séparées par `\n`, indentation exacte).
4. **Modification** : retirer un élément → total mis à jour.
5. **Cas limite** : composite vide → 0.

---

## EXEMPLE : exercice 1 (Système de fichiers)

**A1.** Composant → **ElementSysteme** (nom, `taille()`, `afficher(indentation)`).
**A2.** Feuille → **Fichier** (nom, taille fixe).
**A3.** Composite → **Dossier** (nom, liste d'ElementSysteme).
**A4.** taille : fichier → sa taille ; dossier → somme. afficher : fichier → une ligne ; dossier → sa ligne + enfants indentés.
**A5.** Dossier vide → 0.

**B.** ElementSysteme ◁┈ Fichier, Dossier ; Dossier o── 0..* ElementSysteme ; Dossier : ajouter, retirer.

**C.** Client → Documents : taille() → loop enfants → fichiers + Photos.taille() (qui interroge ses 3 fichiers) → somme.

**D.** Interface → Fichier → Dossier (liste, ajouter, retirer, somme, affichage récursif).

**E.**
1. Documents (2 fichiers) + Photos (3 fichiers) → taille totale calculée à la main ;
2. taille() appelée pareil sur Fichier et Dossier ;
3. affichage indenté exact ;
4. retirer un fichier → taille mise à jour ;
5. dossier vide → 0.

---

## Pièges à éviter
- Liste d'enfants typée `List<Fichier>` → impossible de mettre un dossier dans un dossier.
- `when (enfant) { is Fichier … is Dossier … }` dans le composite : c'est ce que le patron supprime, on appelle juste l'opération.
- Oublier de passer `indentation + 1` aux enfants.
- Calculer le total attendu de tête pendant le test : le poser au brouillon d'abord.
