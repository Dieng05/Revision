# Méthode Builder — les étapes à suivre à l'examen

Phrase à retenir : **« On remplit étape par étape, on vérifie au `construire()`. »**

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **le Produit** : l'objet complexe (Pizza, Ordinateur, Maison…).

**Étape A2.** Lister ses attributs et les **trier en deux colonnes** :
- **obligatoires** → seront vérifiés dans `construire()` ;
- **optionnels** → valeur par défaut (liste vide, `null`, `false`).

**Étape A3.** Repérer les **valeurs fixes** (PETITE / MOYENNE / GRANDE…) → une `enum` chacune. Si une valeur a un prix → le mettre **dans l'enum**.

**Étape A4.** Repérer les **calculs** (prix…) → une opération du Produit.

**Étape A5.** Contraintes : « impossible d'obtenir X sans … » → `construire()` lève une exception si un obligatoire manque. « Configurations prédéfinies » → il faut un **Directeur**.

---

## PARTIE B — Diagramme de classe

**Étape B1.** Le **Produit** : attributs (en lecture seule), constructeur **privé/interne**, opérations de calcul.

**Étape B2.** Les **enums**.

**Étape B3.** Le **Builder** :
- les mêmes attributs que le produit, mais **nullables** (`?`) pour les obligatoires ;
- une méthode par étape : `+ taille(t) : Builder` (**retourne le Builder** → chaînage) ;
- pour une liste : `+ ajouterGarniture(g) : Builder` ;
- `+ construire() : Produit`.

**Étape B4.** (Si demandé) l'interface **Builder** + **ConcreteBuilder**, et le **Directeur** avec `construireMargherita(builder)` etc.

**Étape B5.** Relations :
- `Builder ..> Produit : <<create>>` ;
- `Client --> Builder` ;
- `Directeur --> Builder` ;
- `Produit --> Enum`.

**Étape B6.** Note sur `construire()` : « vérifie les obligatoires puis crée le produit ».

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie : **Client**, **builder**, **produit**.

**Étape C2.** Client crée le builder.

**Étape C3.** Une flèche par étape : `taille(MOYENNE)`, `pate(FINE)`, `sauce(TOMATE)`, `ajouterGarniture(FROMAGE)` → chaque retour = **le builder lui-même**.

**Étape C4.** `construire()` → le builder vérifie (`alt` obligatoire manquant → exception) → `<<create>>` du produit → retour du produit.

**Étape C5.** Client → produit : `prix()`.

**Étape C6 (si Directeur).** Client → directeur : `construireMargherita(builder)` → le directeur enchaîne les étapes à la place du client.

---

## PARTIE D — Développement

**Étape D1.** Les **enums** (avec leur prix si besoin).

**Étape D2.** Le **Produit** : constructeur `private` / `internal`, attributs `val`, la liste en lecture seule, l'opération de calcul.

**Étape D3.** Le **Builder** :
- attributs `private var`, obligatoires en `null` au départ, liste mutable vide ;
- chaque étape : affecter, puis **retourner `this`** ;
- `construire()` : `requireNotNull` / `checkNotNull` sur chaque obligatoire **avec un message**, puis créer le produit (avec une **copie** de la liste).

**Étape D4.** (Si demandé) le **Directeur** : une méthode par configuration prédéfinie qui reçoit un builder et enchaîne les étapes.

**Étape D5.** Un `main` : une pizza construite en chaîne.

---

## PARTIE E — Tests unitaires

**Étape E1.** Recopier chaque ligne « Tests : » en nom de test.

**Étape E2.** Remplir dans cet ordre :
1. **Produit complet** : tous les attributs vérifiés un par un (`assertEquals`).
2. **Calcul** : prix avec plusieurs options (attention aux `Double` : `assertEquals(attendu, reel, 0.001)`).
3. **Minimum** : sans option → liste vide, prix de base.
4. **Cas limite** : un obligatoire manquant → `assertThrows`. **Un test par obligatoire** si le temps le permet.
5. **Bonus** : modifier le builder après `construire()` ne change pas le produit déjà construit.

---

## EXEMPLE : exercice 1 (Pizza)

**A1.** Produit → **Pizza**.
**A2.** Obligatoires → taille, pâte, sauce. Optionnel → garnitures (liste vide).
**A3.** Enums → Taille (avec prix de base), Pate, Sauce, Garniture.
**A4.** Calcul → `prix()` = prix de la taille + 1,50 × nombre de garnitures.
**A5.** Pas de pizza sans taille / pâte / sauce → exception dans `construire()`.

**B.** Pizza (taille, pate, sauce, garnitures, prix()) ; PizzaBuilder (taille?, pate?, sauce?, garnitures ; taille(), pate(), sauce(), ajouterGarniture() : PizzaBuilder ; construire() : Pizza) ; PizzaBuilder ┈> Pizza `<<create>>`.

**C.** Client → create PizzaBuilder → taille(MOYENNE) → pate(FINE) → sauce(TOMATE) → ajouterGarniture(FROMAGE) → construire() → create Pizza → prix().

**D.** Enums → Pizza (constructeur interne) → PizzaBuilder (étapes qui retournent `this`, `construire` avec `requireNotNull`).

**E.**
1. Margherita : 4 attributs vérifiés ;
2. grande + 4 garnitures : prix = base GRANDE + 6,00 ;
3. sans garniture : liste vide, prix = base ;
4. sans sauce → exception.

---

## Pièges à éviter
- Étapes qui ne retournent pas le builder → pas de chaînage.
- Produit avec constructeur public → on peut contourner le builder et la contrainte.
- Vérifier les obligatoires dans les étapes au lieu de `construire()`.
- Passer la liste mutable du builder directement au produit → le produit change si on réutilise le builder.
- Comparer des `Double` sans tolérance.
