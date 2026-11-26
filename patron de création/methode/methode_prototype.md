# Méthode Prototype — les étapes à suivre à l'examen

Phrase à retenir : **« Chaque objet sait se copier lui-même, la copie vit sa propre vie. »**

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **le Prototype** : l'interface / classe abstraite avec l'opération `cloner()` (Forme, Document…).

**Étape A2.** Repérer **les attributs communs** (position, couleur…) → dans la classe abstraite.

**Étape A3.** Repérer **les prototypes concrets** et **leurs attributs propres** (rayon, largeur/hauteur, 3 côtés…).

**Étape A4.** Repérer les **opérations polymorphes** (aire…) → abstraites dans le parent.

**Étape A5.** Contraintes :
- « modifier la copie ne modifie pas l'original » → copie **indépendante** ;
- attribut qui est un **objet ou une liste** → **copie profonde** obligatoire ;
- « registre », « modèles prêts à l'emploi » → un **Registre** (map clé → prototype).

---

## PARTIE B — Diagramme de classe

**Étape B1.** La classe **Prototype** `{abstract}` (ou `<<interface>>`) avec :
- attributs communs ;
- `+ {abstract} cloner() : Prototype` ;
- les opérations abstraites (`aire()`).

**Étape B2.** Les **prototypes concrets** (héritage), avec leurs attributs propres et la redéfinition de `cloner()` et `aire()`.

**Étape B3.** Si un attribut est un objet (ex. Position) → classe à part + **composition**.

**Étape B4.** (Si demandé) le **Registre** : `- prototypes : Map<String, Prototype>`, `+ enregistrer(cle, p)`, `+ creer(cle) : Prototype` (qui renvoie un **clone**).

**Étape B5.** `Client --> Prototype` (le client ne connaît que le type abstrait).

**Étape B6.** Note sur `cloner()` : « renvoie un nouvel objet avec une copie de chaque attribut ».

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie : **Client**, **original** (ex. `c : Cercle`), **copie**.

**Étape C2.** Client → original : `cloner()`.

**Étape C3.** Original → `<<create>>` copie (avec ses propres valeurs : x, y, couleur, rayon).

**Étape C4.** Retour de la copie au client.

**Étape C5.** Client → copie : `setCouleur("bleu")` / `deplacer(…)`.

**Étape C6.** Client → original : `getCouleur()` → « rouge » (inchangé). Note : « original et copie sont deux objets distincts ».

---

## PARTIE D — Développement

**Étape D1.** La **classe abstraite** : constructeur avec les attributs communs (`var` si l'énoncé demande de les modifier), `abstract fun cloner()`, `abstract fun aire()`.

**Étape D2.** Chaque **classe concrète** :
- constructeur = attributs communs + attributs propres ;
- `cloner()` : **retourne un nouvel objet** du même type en repassant toutes les valeurs (type de retour = la classe concrète, c'est permis en Kotlin) ;
- `aire()` : la formule.

**Étape D3.** Attribut objet ou liste → dans `cloner()`, **copier** cet objet / cette liste aussi (`copy()`, `toMutableList()`).

**Étape D4.** (Si demandé) le **Registre** : une map, `creer(cle)` renvoie `prototype.cloner()`, exception si clé inconnue.

**Étape D5.** Un `main` : une liste de formes, `map { it.cloner() }`.

---

## PARTIE E — Tests unitaires

**Étape E1.** Recopier chaque ligne « Tests : » en nom de test.

**Étape E2.** Remplir dans cet ordre :
1. **Mêmes valeurs** : chaque attribut de la copie = celui de l'original.
2. **Objet différent** : `assertNotSame(original, copie)`.
3. **Indépendance** : modifier la copie → l'original n'a pas bougé (et l'inverse si possible).
4. **Polymorphisme** : liste de formes de types différents → `map { it.cloner() }` sans `is` → pour chaque indice : même classe (`original::class == copie::class`), même aire, objet différent.
5. **Copie profonde** (si attribut objet/liste) : modifier la liste de la copie ne touche pas l'original.

---

## EXEMPLE : exercice 1 (Formes)

**A1.** Prototype → **Forme** `cloner()`.
**A2.** Communs → x, y, couleur.
**A3.** Concrets → Cercle(rayon), Rectangle(largeur, hauteur), Triangle(a, b, c).
**A4.** Polymorphe → `aire()` (triangle : formule de Héron).
**A5.** Modifier la copie ne modifie pas l'original.

**B.** Forme `{abstract}` (x, y, couleur ; cloner(), aire() abstraites) ◁— Cercle, Rectangle, Triangle ; Client → Forme.

**C.** Client → c : cloner() → create copie(x, y, "rouge", rayon) → copie.couleur = "bleu" → c.couleur → "rouge".

**D.** Forme abstraite → 3 classes avec `cloner()` qui refait un objet avec toutes les valeurs et `aire()`.

**E.**
1. cercle cloné : même rayon, couleur, position ;
2. `assertNotSame` ;
3. couleur et position de la copie changées → original intact ;
4. liste [Cercle, Rectangle, Triangle] clonée → mêmes classes, mêmes aires.

---

## Pièges à éviter
- `cloner()` qui fait `return this` → même objet, le test `assertNotSame` échoue.
- Copie superficielle d'une liste ou d'un objet → l'original change quand on modifie la copie.
- Utiliser `data class` + `copy()` sans comprendre que `copy()` est **superficiel**.
- Oublier un attribut dans `cloner()` (surtout les attributs du parent).
